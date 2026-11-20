package com.cjlu.hrms.model;

/** Anything that can be paid a monthly amount. Implemented by Employee and Manager. */
public interface Payable {

    double calculateMonthlyPay();
}