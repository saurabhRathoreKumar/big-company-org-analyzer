package com.bigcompany;

import com.bigcompany.model.Employee;
import com.bigcompany.model.EmployeeReportingLineInfo;
import com.bigcompany.model.SalaryViolationDataWrapper;
import com.bigcompany.model.SalaryViolationInfo;
import com.bigcompany.service.ComplianceAuditServiceImpl;
import com.bigcompany.util.CsvFileReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static com.bigcompany.constant.AppCommonConstants.EMPLOYEE_CSV_FILE_PATH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigCompanyApplicationTest {

    @Test
    void main_executesAnalysisFlowWithoutError() throws Exception {
        // Prepare mock data
        Map<String, Employee> employees = Map.of("1", new Employee("1", "Joe", "Doe", null, 60000));
        List<SalaryViolationInfo> emptyViolations = List.of();
        List<EmployeeReportingLineInfo> emptyHierarchy = List.of();


        // Mock static methods and constructor
        try (MockedStatic<CsvFileReader> csvMock = mockStatic(CsvFileReader.class);
             MockedStatic<ComplianceAuditServiceImpl> staticMock = mockStatic(ComplianceAuditServiceImpl.class)) {

            ComplianceAuditServiceImpl complianceAuditServiceMock = mock(ComplianceAuditServiceImpl.class);
            csvMock.when(() -> CsvFileReader.read(EMPLOYEE_CSV_FILE_PATH)).thenReturn(employees);
            staticMock.when(ComplianceAuditServiceImpl::create).thenReturn(complianceAuditServiceMock);
            staticMock.when(() -> ComplianceAuditServiceImpl.printSalaryViolations(anyString(), eq(emptyViolations))).then(inv -> null);
            staticMock.when(() -> ComplianceAuditServiceImpl.printLongHierarchyViolations(emptyHierarchy)).then(inv -> null);
            SalaryViolationDataWrapper salaryViolationDataWrapper = new SalaryViolationDataWrapper();
            salaryViolationDataWrapper.setEarningsTooLowViolations(emptyViolations);
            salaryViolationDataWrapper.setEarningsTooHighViolations(emptyViolations);
            when(complianceAuditServiceMock.reportManagerSalaryViolations(anyMap())).thenReturn(salaryViolationDataWrapper);
            when(complianceAuditServiceMock.reportDeepHierarchies(anyMap())).thenReturn(emptyHierarchy);

            // Run main and verify no exceptions
            assertDoesNotThrow(() -> BigCompanyApplication.main(new String[]{}));

            // verify interactions
            csvMock.verify(() -> CsvFileReader.read(EMPLOYEE_CSV_FILE_PATH));
            verify(complianceAuditServiceMock).reportManagerSalaryViolations(employees);
            verify(complianceAuditServiceMock).reportDeepHierarchies(employees);
            staticMock.verify(() -> ComplianceAuditServiceImpl.printSalaryViolations(anyString(), anyList()), times(2));
            staticMock.verify(() -> ComplianceAuditServiceImpl.printLongHierarchyViolations(anyList()));

        }
    }
}
