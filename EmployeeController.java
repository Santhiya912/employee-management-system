package com.ems.controller;

import com.ems.dto.EmployeeDTO;
import com.ems.model.Employee;
import com.ems.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // POST /api/employees — Create employee
    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody EmployeeDTO dto) {
        EmployeeDTO created = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/employees — Get all employees (optional filters)
    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Employee.Status status,
            @RequestParam(required = false) String search) {

        List<EmployeeDTO> result;

        if (search != null && !search.isBlank()) {
            result = employeeService.searchEmployees(search);
        } else if (department != null && status != null) {
            result = employeeService.getEmployeesByDepartment(department)
                    .stream()
                    .filter(e -> e.getStatus() == status)
                    .toList();
        } else if (department != null) {
            result = employeeService.getEmployeesByDepartment(department);
        } else if (status != null) {
            result = employeeService.getEmployeesByStatus(status);
        } else {
            result = employeeService.getAllEmployees();
        }

        return ResponseEntity.ok(result);
    }

    // GET /api/employees/{id} — Get by database ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // GET /api/employees/empid/{employeeId} — Get by employee code (EMP001 etc.)
    @GetMapping("/empid/{employeeId}")
    public ResponseEntity<EmployeeDTO> getByEmployeeId(@PathVariable String employeeId) {
        return ResponseEntity.ok(employeeService.getEmployeeByEmployeeId(employeeId));
    }

    // PUT /api/employees/{id} — Full update
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO dto) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, dto));
    }

    // PATCH /api/employees/{id}/status — Update status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<EmployeeDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam Employee.Status status) {
        return ResponseEntity.ok(employeeService.updateEmployeeStatus(id, status));
    }

    // DELETE /api/employees/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
    }

    // GET /api/employees/stats/dashboard
    @GetMapping("/stats/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(employeeService.getDashboardStats());
    }

    // GET /api/employees/stats/by-department
    @GetMapping("/stats/by-department")
    public ResponseEntity<Map<String, Long>> getCountByDepartment() {
        return ResponseEntity.ok(employeeService.getEmployeeCountByDepartment());
    }
}
