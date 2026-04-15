package com.ems.service;

import com.ems.dto.EmployeeDTO;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.model.Employee;
import com.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Employee with email '" + dto.getEmail() + "' already exists");
        }

        Employee employee = dto.toEntity();
        String generatedId = generateEmployeeId();
        employee.setEmployeeId(generatedId);

        Employee saved = employeeRepository.save(employee);
        return EmployeeDTO.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = findOrThrow(id);
        return EmployeeDTO.fromEntity(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeByEmployeeId(String employeeId) {
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));
        return EmployeeDTO.fromEntity(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(EmployeeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department)
                .stream()
                .map(EmployeeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByStatus(Employee.Status status) {
        return employeeRepository.findByStatus(status)
                .stream()
                .map(EmployeeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchEmployees(String query) {
        return employeeRepository.searchEmployees(query)
                .stream()
                .map(EmployeeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        Employee existing = findOrThrow(id);

        // Check email conflict with another employee
        if (!existing.getEmail().equals(dto.getEmail()) &&
                employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email '" + dto.getEmail() + "' is already in use");
        }

        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setEmail(dto.getEmail());
        existing.setDepartment(dto.getDepartment());
        existing.setRole(dto.getRole());
        existing.setSalary(dto.getSalary());
        existing.setJoinDate(dto.getJoinDate());
        if (dto.getStatus() != null) existing.setStatus(dto.getStatus());

        return EmployeeDTO.fromEntity(employeeRepository.save(existing));
    }

    @Override
    public EmployeeDTO updateEmployeeStatus(Long id, Employee.Status status) {
        Employee employee = findOrThrow(id);
        employee.setStatus(status);
        return EmployeeDTO.fromEntity(employeeRepository.save(employee));
    }

    @Override
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        long total = employeeRepository.count();
        long active = employeeRepository.findByStatus(Employee.Status.ACTIVE).size();
        long onLeave = employeeRepository.findByStatus(Employee.Status.ON_LEAVE).size();
        long inactive = employeeRepository.findByStatus(Employee.Status.INACTIVE).size();
        long departments = employeeRepository.countDistinctDepartments();
        Double avgSalary = employeeRepository.findAverageSalary();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEmployees", total);
        stats.put("activeEmployees", active);
        stats.put("onLeave", onLeave);
        stats.put("inactiveEmployees", inactive);
        stats.put("totalDepartments", departments);
        stats.put("averageSalary", avgSalary != null ? Math.round(avgSalary) : 0);
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getEmployeeCountByDepartment() {
        return employeeRepository.countByDepartment()
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]
                ));
    }

    // --- Helpers ---

    private Employee findOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private String generateEmployeeId() {
        long count = employeeRepository.count() + 1;
        return String.format("EMP%03d", count);
    }
}
