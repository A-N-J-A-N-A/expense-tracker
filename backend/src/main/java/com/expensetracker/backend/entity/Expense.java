package com.expensetracker.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expense") // Table name in lowercase
@Getter
@Setter
@NoArgsConstructor // Required by JPA
public class Expense {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotNull(message = "Amount cannot be null")
        @Positive(message = "Amount must be positive")
        private Double amount;

        @NotBlank(message = "Category cannot be blank")
        private String category;

        private String description;

        @NotNull(message = "Date cannot be null")
        private LocalDate date;

        // Timestamp when record is created
        private LocalDateTime createdAt;

        //  Optional constructor for creating new expenses
        public Expense(Double amount, String category, String description, LocalDate date) {
            this.amount = amount;
            this.category = category;
            this.description = description;
            this.date = date;
            this.createdAt = LocalDateTime.now(); // Set timestamp automatically
        }

//        // Optional: Set createdAt before persisting if not already set
//        @PrePersist
//        protected void onCreate() {
//            if (createdAt == null) {
//                createdAt = LocalDateTime.now();
//            }
//        }

}
