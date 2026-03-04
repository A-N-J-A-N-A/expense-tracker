package com.expensetracker.backend.dto;

import java.util.List;

public class BudgetStatusDTO {

    private int year;
    private int month;
    private double budget;
    private double totalExpense;
    private boolean exceeded;
    private double overBy;
    private List<CategoryAmount> topCategories;

    public BudgetStatusDTO(
            int year,
            int month,
            double budget,
            double totalExpense,
            boolean exceeded,
            double overBy,
            List<CategoryAmount> topCategories) {

        this.year = year;
        this.month = month;
        this.budget = budget;
        this.totalExpense = totalExpense;
        this.exceeded = exceeded;
        this.overBy = overBy;
        this.topCategories = topCategories;
    }

    // getters only (immutable response)
    public int getYear() { return year; }
    public int getMonth() { return month; }
    public double getBudget() { return budget; }
    public double getTotalExpense() { return totalExpense; }
    public boolean isExceeded() { return exceeded; }
    public double getOverBy() { return overBy; }
    public List<CategoryAmount> getTopCategories() { return topCategories; }

    // Inner DTO for category contribution
    public static class CategoryAmount {
        private String category;
        private double amount;

        public CategoryAmount(String category, double amount) {
            this.category = category;
            this.amount = amount;
        }

        public String getCategory() { return category; }
        public double getAmount() { return amount; }
    }
}
