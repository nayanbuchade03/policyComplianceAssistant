package com.project2.policyComplianceAssistant.config;

import com.project2.policyComplianceAssistant.entity.Employee;
import com.project2.policyComplianceAssistant.repository.EmployeeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;

@Configuration
public class ComplianceTools {

    public record DepartmentRequest(String department) {}

    @Bean
    @Description("Get a list of employees in a specific department to check their policy compliance status")
    public Function<DepartmentRequest, List<Employee>> getEmployeesByDepartment(EmployeeRepository repository) {
        return request -> {
            System.out.println("AI is executing SQL query for department: " + request.department() + "\n");
            return repository.findByDepartmentIgnoreCase(request.department());
        };
    }
}