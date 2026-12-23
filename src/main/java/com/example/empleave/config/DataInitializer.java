package com.example.empleave.config;

import com.example.empleave.entity.Employee;
import com.example.empleave.entity.LeaveBalance;
import com.example.empleave.repository.EmployeeRepository;
import com.example.empleave.repository.LeaveBalanceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDemoData(EmployeeRepository employeeRepository,
                                   LeaveBalanceRepository balanceRepository) {
        return args -> {
            seedEmployee(employeeRepository, balanceRepository, "Anjali Singh",
                "anjali@demo.com", "Engineering", "Software Engineer");
            seedEmployee(employeeRepository, balanceRepository, "Rahul Sharma",
                "rahul@demo.com", "Human Resources", "HR Associate");
            seedEmployee(employeeRepository, balanceRepository, "Demo Manager",
                "manager@demo.com", "Engineering", "Engineering Manager");
        };
    }

    private void seedEmployee(EmployeeRepository employees, LeaveBalanceRepository balances,
                              String name, String email, String department, String designation) {
        Employee employee = employees.findByEmail(email).orElseGet(() -> {
            Employee e = new Employee();
            e.setName(name);
            e.setEmail(email);
            e.setDepartment(department);
            e.setDesignation(designation);
            e.setActive(true);
            return employees.save(e);
        });
        if (!balances.existsByEmployeeId(employee.getId())) {
            LeaveBalance balance = new LeaveBalance();
            balance.setEmployeeId(employee.getId());
            balance.setTotalDays(20);
            balance.setUsedDays(0);
            balances.save(balance);
        }
    }
}
