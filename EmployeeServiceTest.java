package com.ems.service;

import com.ems.dto.EmployeeDTO;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.model.Employee;
import com.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee sampleEmployee;
    private EmployeeDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee("EMP001", "Arjun", "Sharma",
                "arjun@company.com", "Engineering", "Sr. Developer",
                1400000.0, LocalDate.of(2021, 3, 15), Employee.Status.ACTIVE);
        sampleEmployee.setId(1L);

        sampleDTO = new EmployeeDTO();
        sampleDTO.setFirstName("Arjun");
        sampleDTO.setLastName("Sharma");
        sampleDTO.setEmail("arjun@company.com");
        sampleDTO.setDepartment("Engineering");
        sampleDTO.setRole("Sr. Developer");
        sampleDTO.setSalary(1400000.0);
        sampleDTO.setStatus(Employee.Status.ACTIVE);
    }

    @Test
    void createEmployee_success() {
        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(employeeRepository.count()).thenReturn(0L);
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        EmployeeDTO result = employeeService.createEmployee(sampleDTO);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Arjun");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsException() {
        when(employeeRepository.existsByEmail(anyString())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(sampleDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void getEmployeeById_found() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertThat(result.getEmail()).isEqualTo("arjun@company.com");
    }

    @Test
    void getEmployeeById_notFound_throwsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllEmployees_returnsList() {
        when(employeeRepository.findAll()).thenReturn(List.of(sampleEmployee));

        List<EmployeeDTO> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDepartment()).isEqualTo("Engineering");
    }

    @Test
    void deleteEmployee_success() {
        when(employeeRepository.existsById(1L)).thenReturn(true);
        doNothing().when(employeeRepository).deleteById(1L);

        assertThatCode(() -> employeeService.deleteEmployee(1L)).doesNotThrowAnyException();
        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void deleteEmployee_notFound_throwsException() {
        when(employeeRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateEmployeeStatus_success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any())).thenReturn(sampleEmployee);

        EmployeeDTO result = employeeService.updateEmployeeStatus(1L, Employee.Status.ON_LEAVE);
        assertThat(result).isNotNull();
    }
}
