package com.ems.service;

import com.ems.dto.EmployeeDTO;
import com.ems.model.Employee;

import java.util.List;
import java.util.Map;

public interface EmployeeService {

    EmployeeDTO createEmployee(EmployeeDTO dto);

    EmployeeDTO getEmployeeById(Long id);

    EmployeeDTO getEmployeeByEmployeeId(String employeeId);

    List<EmployeeDTO> getAllEmployees();

    List<EmployeeDTO> getEmployeesByDepartment(String department);

    List<EmployeeDTO> getEmployeesByStatus(Employee.Status status);

    List<EmployeeDTO> searchEmployees(String query);

    EmployeeDTO updateEmployee(Long id, EmployeeDTO dto);

    EmployeeDTO updateEmployeeStatus(Long id, Employee.Status status);

    void deleteEmployee(Long id);

    Map<String, Object> getDashboardStats();

    Map<String, Long> getEmployeeCountByDepartment();
}
