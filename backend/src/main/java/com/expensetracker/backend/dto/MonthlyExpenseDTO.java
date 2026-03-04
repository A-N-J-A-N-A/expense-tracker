package com.expensetracker.backend.dto;

public class MonthlyExpenseDTO {

    private Integer year;
    private Integer month;
    private Double total;

    public MonthlyExpenseDTO(Integer year, Integer month, Double total) {
        this.year = year;
        this.month = month;
        this.total = total;
    }

    public Integer getYear() {
        return year;
    }

    public Integer getMonth() {
        return month;
    }

    public Double getTotal() {
        return total;
    }
}
