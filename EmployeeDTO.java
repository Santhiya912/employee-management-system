package com.ems.dto;

import com.ems.model.Employee;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class EmployeeDTO {

    private Long id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Role is required")
    private String role;

    @NotNull(message = "Salary is required")
    @Min(value = 0, message = "Salary must be positive")
    private Double salary;

    private LocalDate joinDate;

    private Employee.Status status;

    private String employeeId;

    // Constructors
    public EmployeeDTO() {}

    public static EmployeeDTO fromEntity(Employee e) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.id = e.getId();
        dto.employeeId = e.getEmployeeId();
        dto.firstName = e.getFirstName();
        dto.lastName = e.getLastName();
        dto.email = e.getEmail();
        dto.department = e.getDepartment();
        dto.role = e.getRole();
        dto.salary = e.getSalary();
        dto.joinDate = e.getJoinDate();
        dto.status = e.getStatus();
        return dto;
    }

    public Employee toEntity() {
        Employee e = new Employee();
        e.setFirstName(this.firstName);
        e.setLastName(this.lastName);
        e.setEmail(this.email);
        e.setDepartment(this.department);
        e.setRole(this.role);
        e.setSalary(this.salary);
        e.setJoinDate(this.joinDate);
        e.setStatus(this.status != null ? this.status : Employee.Status.ACTIVE);
        return e;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Double getSalary() { return salary; }
    public void setSalary(Double salary) { this.salary = salary; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public Employee.Status getStatus() { return status; }
    public void setStatus(Employee.Status status) { this.status = status; }
}
