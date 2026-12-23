package com.example.empleave.controller;

import com.example.empleave.dto.LeaveRequestDto;
import com.example.empleave.dto.ReviewLeaveDto;
import com.example.empleave.entity.LeaveBalance;
import com.example.empleave.entity.LeaveRequest;
import com.example.empleave.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {
    private final LeaveService service;

    public LeaveController(LeaveService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public LeaveRequest submit(@Valid @RequestBody LeaveRequestDto request, Principal principal) {
        return service.submit(principal.getName(), request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<LeaveRequest> myLeaves(Principal principal) {
        return service.myLeaves(principal.getName());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public List<LeaveRequest> pending() { return service.pendingLeaves(); }

    @GetMapping("/balance")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public LeaveBalance balance(Principal principal) { return service.balance(principal.getName()); }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public LeaveRequest approve(@PathVariable Long id, @RequestBody(required = false) ReviewLeaveDto dto) {
        return service.approve(id, dto == null ? null : dto.comment());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public LeaveRequest reject(@PathVariable Long id, @RequestBody(required = false) ReviewLeaveDto dto) {
        return service.reject(id, dto == null ? null : dto.comment());
    }
}
