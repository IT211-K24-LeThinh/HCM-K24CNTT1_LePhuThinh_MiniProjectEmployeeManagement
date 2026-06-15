package com.example.library.controller;

import com.example.library.entity.Employee;
import com.example.library.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllEmployees_Return200() throws Exception {
        Employee emp1 = new Employee("Nguyen Van A", "Engineering", 15000000);
        emp1.setId(1L);
        Employee emp2 = new Employee("Tran Thi B", "Human Resources", 12000000);
        emp2.setId(2L);
        List<Employee> employees = Arrays.asList(emp1, emp2);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Nguyen Van A"))
                .andExpect(jsonPath("$[1].fullName").value("Tran Thi B"));
    }

    @Test
    void getEmployeeById_Found_Return200() throws Exception {
        Employee employee = new Employee("Nguyen Van A", "Engineering", 15000000);
        employee.setId(1L);
        when(employeeService.getById(1L)).thenReturn(employee);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.department").value("Engineering"));
    }

    @Test
    void getEmployeeById_NotFound_Return404() throws Exception {
        when(employeeService.getById(99L)).thenThrow(new RuntimeException("Employee not found with id: 99"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addEmployee_Return201() throws Exception {
        Employee employee = new Employee("Nguyen Van A", "Engineering", 15000000);
        Employee savedEmployee = new Employee("Nguyen Van A", "Engineering", 15000000);
        savedEmployee.setId(1L);
        when(employeeService.addEmployee(any(Employee.class))).thenReturn(savedEmployee);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Nguyen Van A"));
    }
}
