package com.example.empleave.service;

import com.example.empleave.dto.EmployeeRequest;
import com.example.empleave.entity.Employee;
import com.example.empleave.entity.LeaveBalance;
import com.example.empleave.exception.BadRequestException;
import com.example.empleave.exception.ResourceNotFoundException;
import com.example.empleave.repository.EmployeeRepository;
import com.example.empleave.repository.LeaveBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employees;
    private final LeaveBalanceRepository balances;

    public EmployeeService(EmployeeRepository employees, LeaveBalanceRepository balances) {
        this.employees = employees;
        this.balances = balances;
    }

    public List<Employee> getAll() { return employees.findAll(); }

    public Employee getById(Long id) {
        return employees.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    public Employee getByEmail(String email) {
        return employees.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("No employee profile for login: " + email));
    }

    @Transactional
    public Employee create(EmployeeRequest request) {
        if (employees.existsByEmail(request.email())) {
            throw new BadRequestException("An employee with this email already exists");
        }
        Employee employee = new Employee();
        apply(employee, request);
        Employee saved = employees.save(employee);

        LeaveBalance balance = new LeaveBalance();
        balance.setEmployeeId(saved.getId());
        balance.setTotalDays(20);
        balance.setUsedDays(0);
        balances.save(balance);
        return saved;
    }

    @Transactional
    public Employee update(Long id, EmployeeRequest request) {
        Employee employee = getById(id);
        employees.findByEmail(request.email()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Email is already used by another employee");
            }
        });
        apply(employee, request);
        return employees.save(employee);
    }

    @Transactional
    public void deactivate(Long id) {
        Employee employee = getById(id);
        employee.setActive(false);
        employees.save(employee);
    }

    private void apply(Employee employee, EmployeeRequest request) {
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setActive(true);
    }
}
