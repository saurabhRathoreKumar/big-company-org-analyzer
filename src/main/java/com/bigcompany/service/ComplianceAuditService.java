package com.bigcompany.service;

import com.bigcompany.model.Employee;
import com.bigcompany.model.EmployeeReportingLineInfo;
import com.bigcompany.model.SalaryViolationDataWrapper;

import java.util.List;
import java.util.Map;

public interface ComplianceAuditService {
    SalaryViolationDataWrapper reportManagerSalaryViolations(Map<String, Employee> employees);
    List<EmployeeReportingLineInfo> reportDeepHierarchies(Map<String, Employee> employees);
}
