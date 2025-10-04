package com.bigcompany.model;

public class SalaryViolationInfo {
    private Employee employee;
    private double violationPercentage;

    public Employee getEmployee() {
        return employee;
    }
    public double getViolationPercentage() {
        return violationPercentage;
    }

    public SalaryViolationInfo(Employee employee, double violationPercentage) {
        this.employee = employee;
        this.violationPercentage = violationPercentage;
    }
}
