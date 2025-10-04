package com.bigcompany.service;

import com.bigcompany.model.Employee;
import com.bigcompany.model.EmployeeReportingLineInfo;
import com.bigcompany.model.SalaryViolationDataWrapper;
import com.bigcompany.model.SalaryViolationInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplianceAuditServiceImpl implements ComplianceAuditService {

    static final Logger logger = LoggerFactory.getLogger(ComplianceAuditServiceImpl.class);

    /**
     * @Description A manager's salary must be at least 20% greater than the average salary of their direct subordinates,
     *         but no more than 50% greater than that average.
     * @param employeesMap
     * @return SalaryViolationDataWrapper: The method returns a SalaryViolationDataWrapper containing two lists:
     *     one for managers earning too little and another for those earning too much.
     */
    public SalaryViolationDataWrapper reportManagerSalaryViolations(Map<String, Employee> employeesMap) {
        List<SalaryViolationInfo> earningsTooLowViolations = new ArrayList<>();
        List<SalaryViolationInfo> earningsTooHighViolations = new ArrayList<>();

        for (Employee manager : employeesMap.values()) {
            if (manager.getSubordinates().isEmpty()) continue;
            double avg = manager.getSubordinates().stream().mapToDouble(Employee::getSalary).average().orElse(0);
            double minAllowed = avg * 1.2;
            double maxAllowed = avg * 1.5;
            if (manager.getSalary() < minAllowed) {
                earningsTooLowViolations.add(new SalaryViolationInfo(manager, (minAllowed - manager.getSalary()) / manager.getSalary() * 100));
            } else if (manager.getSalary() > maxAllowed) {
                earningsTooHighViolations.add(new SalaryViolationInfo(manager, (manager.getSalary() - maxAllowed) / manager.getSalary() * 100));
            }
        }


        SalaryViolationDataWrapper dataWrapper = new SalaryViolationDataWrapper();
        dataWrapper.setEarningsTooLowViolations(earningsTooLowViolations);
        dataWrapper.setEarningsTooHighViolations(earningsTooHighViolations);
        return dataWrapper;
    }

    /**
     * @Description This method prints out salary violations with a custom message.
     * @param message
     * @param earningsTooLowViolations
     */
    public static void printSalaryViolations(String message, List<SalaryViolationInfo> earningsTooLowViolations) {
        if (!earningsTooLowViolations.isEmpty()) {
            logger.info(message);
            for (SalaryViolationInfo violation: earningsTooLowViolations) {
                Employee e = violation.getEmployee();
                logger.info("employeeId: {}, firstName: {}, lastName:{} and Percentage: {}%"
                        ,e.getId(), e.getFirstName(), e.getLastName(), String.format("%.2f", violation.getViolationPercentage()));
            }
        }
    }

    /**
     * @Description The reporting hierarchy must not exceed 4 levels of depth from the CEO down to the lowest-level employee.
     * @param employees
     * @return List<EmployeeReportingLineInfo>: The method returns a list of EmployeeReportingLineInfo objects for employees
     *         whose reporting line depth exceeds 4 levels.
     */

    public List<EmployeeReportingLineInfo> reportDeepHierarchies(Map<String, Employee> employees) {
        Employee ceo = employees.values().stream().filter(e -> e.getManagerId() == null).findFirst().orElse(null);
        if (ceo == null) {
            logger.info("No CEO found.");
            throw new IllegalStateException("No CEO found");
        }

        Map<String, Integer> depthMap = new HashMap<>();
        dfsDepth(ceo, 0, depthMap);

        List<EmployeeReportingLineInfo> deepHierarchyViolations = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : depthMap.entrySet()) {
            if (entry.getValue() > 4) {
                EmployeeReportingLineInfo info = new EmployeeReportingLineInfo(employees.get(entry.getKey()), entry.getValue());
                deepHierarchyViolations.add(info);
            }
        }

        return deepHierarchyViolations;

    }

    /**
     * @Description This method prints out employees with long reporting lines (more than 4 levels deep).
     * @param deepHierarchyViolations
     */

    public static void printLongHierarchyViolations(List<EmployeeReportingLineInfo> deepHierarchyViolations) {
        if (!deepHierarchyViolations.isEmpty()) {
            logger.info("##### Below are the details of employees having long reporting lines (more than 4 levels deep) #####");
            for (EmployeeReportingLineInfo employeeReportingLineInfo : deepHierarchyViolations) {
                Employee e = employeeReportingLineInfo.employee();
                logger.info("employeeId: {}, firstName: {}, lastName:{} and reporting line depth: {}",
                        e.getId(), e.getFirstName(), e.getLastName(), employeeReportingLineInfo.reportingLineDepth());
            }
        }
    }

    private void dfsDepth(Employee e, int depth, Map<String, Integer> depthMap) {
        depthMap.put(e.getId(), depth);
        for (Employee sub : e.getSubordinates()) {
            dfsDepth(sub, depth + 1, depthMap);
        }
    }

    public static ComplianceAuditServiceImpl create() {
        return new ComplianceAuditServiceImpl();
    }


}
