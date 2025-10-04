package com.bigcompany;

import com.bigcompany.model.Employee;
import com.bigcompany.model.EmployeeReportingLineInfo;
import com.bigcompany.model.SalaryViolationDataWrapper;
import com.bigcompany.service.ComplianceAuditServiceImpl;
import com.bigcompany.util.CsvFileReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;

import static com.bigcompany.constant.AppCommonConstants.EMPLOYEE_CSV_FILE_PATH;

public class BigCompanyApplication {

    private static final Logger logger = LoggerFactory.getLogger(BigCompanyApplication.class);

    public static void main(String[] args) throws FileNotFoundException {
        Map<String, Employee> employees = CsvFileReader.read(EMPLOYEE_CSV_FILE_PATH);
        ComplianceAuditServiceImpl complianceAuditService = ComplianceAuditServiceImpl.create();

        // Analyze and get salary violations (list of managers earning too little or too more than the allowed range)
        SalaryViolationDataWrapper salaryViolationDataWrapper = complianceAuditService.reportManagerSalaryViolations(employees);

        // Print managers who earn less than they should (less than minimum allowed)
        ComplianceAuditServiceImpl.printSalaryViolations("##### Below are the details of managers who earn less than they should (less than minimum allowed) #####",
                salaryViolationDataWrapper.getEarningsTooLowViolations());

        // Print managers who earn more than they should (greater than maximum allowed)
        ComplianceAuditServiceImpl.printSalaryViolations("##### Below are the details of managers who earn more than they should (greater than maximum allowed) #####",
                salaryViolationDataWrapper.getEarningsTooHighViolations());

        // Analyze and get deep hierarchy violations
        List<EmployeeReportingLineInfo> employeeReportingLineInfos =  complianceAuditService.reportDeepHierarchies(employees);

        // Print deep hierarchy violations
        ComplianceAuditServiceImpl.printLongHierarchyViolations(employeeReportingLineInfos);

        logger.info("Analysis completed successfully.");
    }
}
