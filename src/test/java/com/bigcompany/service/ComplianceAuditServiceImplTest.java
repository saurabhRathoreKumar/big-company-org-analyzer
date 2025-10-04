package com.bigcompany.service;

import com.bigcompany.model.Employee;
import com.bigcompany.model.EmployeeReportingLineInfo;
import com.bigcompany.model.SalaryViolationDataWrapper;
import com.bigcompany.model.SalaryViolationInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComplianceAuditServiceImplTest {

    private Map<String, Employee> employees;
    private ComplianceAuditServiceImpl service;
    private Logger mockLogger;

    @BeforeEach
    void setUp() {
        // CEO
        Employee ceo = new Employee("1", "Alice", "Smith", null, 90000);
        // Manager
        Employee mgr = new Employee("2", "Bob", "Johnson", "1", 40000);
        // Employee
        Employee emp = new Employee("3", "Carol", "Williams", "2", 42000);

        ceo.getSubordinates().add(mgr);
        mgr.getSubordinates().add(emp);

        employees = new HashMap<>();
        employees.put(ceo.getId(), ceo);
        employees.put(mgr.getId(), mgr);
        employees.put(emp.getId(), emp);

        service = new ComplianceAuditServiceImpl();
    }

    @Test
    void testReportManagerSalaryViolations_detectsViolations() {
        SalaryViolationDataWrapper result = service.reportManagerSalaryViolations(employees);

        List<SalaryViolationInfo> tooLow = result.getEarningsTooLowViolations();
        List<SalaryViolationInfo> tooHigh = result.getEarningsTooHighViolations();

        assertFalse(tooLow.isEmpty() || tooHigh.isEmpty());
        // At least one violation should be present for this setup
    }

    @Test
    void testReportManagerSalaryViolations_noViolations() {
        // Set salaries so all are within allowed range
        employees.put("1",
                new Employee("1", "A", "A1", null, 60000)); // CEO
        employees.put("2", new Employee("2", "B", "B1", "1", 50000)); // Manager
        employees.put("3", new Employee("3", "C", "C1", "2", 40000)); // Employee

        SalaryViolationDataWrapper result = service.reportManagerSalaryViolations(employees);

        assertTrue(result.getEarningsTooLowViolations().isEmpty());
        assertTrue(result.getEarningsTooHighViolations().isEmpty());
    }

    @Test
    void testReportDeepHierarchies_detectsDeepHierarchy() {
        // Add deep hierarchy: ceo -> mgr -> emp -> emp2 -> emp3 -> emp4 (depth 5)
        Employee emp2 = new Employee("4", "Dan", "Brown", "3", 43000);
        Employee emp3 = new Employee("5", "Eve", "White", "4", 44000);
        Employee emp4 = new Employee("6", "Frank", "Black", "5", 45000);
        employees.get("3").getSubordinates().add(emp2);
        emp2.getSubordinates().add(emp3);
        emp3.getSubordinates().add(emp4);
        employees.put(emp2.getId(), emp2);
        employees.put(emp3.getId(), emp3);
        employees.put(emp4.getId(), emp4);

        List<EmployeeReportingLineInfo> result = service.reportDeepHierarchies(employees);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(info -> info.employee().getId().equals("6")));
    }

    @Test
    void testReportDeepHierarchies_noDeepHierarchy() {
        List<EmployeeReportingLineInfo> result = service.reportDeepHierarchies(employees);
        assertTrue(result.isEmpty());
    }

}