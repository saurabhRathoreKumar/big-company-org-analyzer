package com.bigcompany.model;

import java.util.List;

public class SalaryViolationDataWrapper {
    List<SalaryViolationInfo> earningsTooLowViolations;
    List<SalaryViolationInfo> earningsTooHighViolations;

    public List<SalaryViolationInfo> getEarningsTooLowViolations() {
        return earningsTooLowViolations;
    }
    public List<SalaryViolationInfo> getEarningsTooHighViolations() {
        return earningsTooHighViolations;
    }

    public void setEarningsTooLowViolations(List<SalaryViolationInfo> earningsTooLowViolations) {
        this.earningsTooLowViolations = earningsTooLowViolations;
    }

    public void setEarningsTooHighViolations(List<SalaryViolationInfo> earningsTooHighViolations) {
        this.earningsTooHighViolations = earningsTooHighViolations;
    }
}
