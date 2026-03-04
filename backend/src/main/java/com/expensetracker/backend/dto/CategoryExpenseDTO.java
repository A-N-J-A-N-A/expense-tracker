package com.expensetracker.backend.dto;

import lombok.Getter;

@Getter
public class CategoryExpenseDTO {

    private String category;
    private Double total;

    public CategoryExpenseDTO(String category, Double total) {
        this.category = category;
        this.total = total;
    }

}
