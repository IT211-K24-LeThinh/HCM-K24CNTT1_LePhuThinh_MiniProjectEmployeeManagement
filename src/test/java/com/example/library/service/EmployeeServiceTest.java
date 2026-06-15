package com.example.library.service;

import com.example.library.entity.Employee;
import com.example.library.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_ReturnList() {
        Employee emp1 = new Employee("Nguyen Van A", "Engineering", 15000000);
        Employee emp2 = new Employee("Tran Thi B", "Human Resources", 12000000);
        List<Employee> employees = Arrays.asList(emp1, emp2);
        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void getById_Found() {
        Employee employee = new Employee("Nguyen Van A", "Engineering", 15000000);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        Employee result = employeeService.getById(1L);

        assertNotNull(result);
        assertEquals("Nguyen Van A", result.getFullName());
        assertEquals("Engineering", result.getDepartment());
        assertEquals(15000000, result.getSalary());
    }

    @Test
    void getById_NotFound_ThrowException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getById(99L));
        assertTrue(exception.getMessage().contains("Employee not found"));
    }

    @Test
    void addEmployee_Success() {
        Employee employee = new Employee("Nguyen Van A", "Engineering", 15000000);
        Employee savedEmployee = new Employee("Nguyen Van A", "Engineering", 15000000);
        savedEmployee.setId(1L);
        when(employeeRepository.save(employee)).thenReturn(savedEmployee);

        Employee result = employeeService.addEmployee(employee);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Nguyen Van A", result.getFullName());
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void deleteEmployee_RemovesCorrectElement() {
        Employee employee = new Employee("Nguyen Van A", "Engineering", 15000000);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(employeeRepository).delete(employee);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).delete(employee);
    }
}
