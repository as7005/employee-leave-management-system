package com.example.empleave.service;

import com.example.empleave.dto.LeaveRequestDto;
import com.example.empleave.entity.*;
import com.example.empleave.exception.BadRequestException;
import com.example.empleave.exception.ResourceNotFoundException;
import com.example.empleave.repository.LeaveBalanceRepository;
import com.example.empleave.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveService {
    private final LeaveRequestRepository leaves;
    private final LeaveBalanceRepository balances;
    private final EmployeeService employees;

    public LeaveService(LeaveRequestRepository leaves, LeaveBalanceRepository balances,
                        EmployeeService employees) {
        this.leaves = leaves;
        this.balances = balances;
        this.employees = employees;
    }

    @Transactional
    public LeaveRequest submit(String email, LeaveRequestDto request) {
        Employee employee = employees.getByEmail(email);
        if (!employee.isActive()) throw new BadRequestException("Inactive employees cannot request leave");
        if (request.startDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Leave start date cannot be in the past");
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date must be on or after start date");
        }

        List<LeaveStatus> blockingStatuses = List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED);
        boolean overlap = leaves.existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            employee.getId(), blockingStatuses, request.endDate(), request.startDate());
        if (overlap) throw new BadRequestException("This leave overlaps an existing pending or approved request");

        int days = (int) ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + 1;
        LeaveBalance balance = getBalance(employee.getId());

        int pendingDays = leaves.findByEmployeeIdAndStatus(employee.getId(), LeaveStatus.PENDING)
            .stream().mapToInt(this::numberOfDays).sum();
        if (balance.getUsedDays() + pendingDays + days > balance.getTotalDays()) {
            throw new BadRequestException("Insufficient leave balance");
        }

        LeaveRequest leave = new LeaveRequest();
        leave.setEmployeeId(employee.getId());
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setReason(request.reason());
        leave.setStatus(LeaveStatus.PENDING);
        return leaves.save(leave);
    }

    public List<LeaveRequest> myLeaves(String email) {
        Employee employee = employees.getByEmail(email);
        return leaves.findByEmployeeIdOrderByCreatedAtDesc(employee.getId());
    }

    public List<LeaveRequest> pendingLeaves() {
        return leaves.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING);
    }

    public LeaveBalance balance(String email) {
        Employee employee = employees.getByEmail(email);
        return getBalance(employee.getId());
    }

    @Transactional
    public LeaveRequest approve(Long id, String comment) {
        LeaveRequest leave = getLeave(id);
        ensurePending(leave);
        LeaveBalance balance = getBalance(leave.getEmployeeId());
        int days = numberOfDays(leave);
        if (balance.getUsedDays() + days > balance.getTotalDays()) {
            throw new BadRequestException("Insufficient balance to approve this request");
        }
        balance.setUsedDays(balance.getUsedDays() + days);
        balances.save(balance);
        leave.setStatus(LeaveStatus.APPROVED);
        leave.setReviewerComment(comment);
        return leaves.save(leave);
    }

    @Transactional
    public LeaveRequest reject(Long id, String comment) {
        LeaveRequest leave = getLeave(id);
        ensurePending(leave);
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setReviewerComment(comment);
        return leaves.save(leave);
    }

    private LeaveRequest getLeave(Long id) {
        return leaves.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));
    }

    private LeaveBalance getBalance(Long employeeId) {
        return balances.findByEmployeeId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Leave balance not found for employee: " + employeeId));
    }

    private void ensurePending(LeaveRequest leave) {
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending leave requests can be reviewed");
        }
    }

    private int numberOfDays(LeaveRequest leave) {
        return (int) ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
    }
}
