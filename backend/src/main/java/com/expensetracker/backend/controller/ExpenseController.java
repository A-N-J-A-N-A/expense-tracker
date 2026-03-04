package com.expensetracker.backend.controller;

import com.expensetracker.backend.dto.BudgetStatusDTO;
import com.expensetracker.backend.dto.CategoryExpenseDTO;
import com.expensetracker.backend.dto.MonthlyExpenseDTO;
import com.expensetracker.backend.entity.Expense;
import com.expensetracker.backend.service.ExpenseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "http://localhost:5500")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(
            @Valid @RequestBody Expense expense) {
        return ResponseEntity.ok(
                expenseService.addExpense(expense)
        );
    }

    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {
        return ResponseEntity.ok(
                expenseService.getAllExpenses()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody Expense expense) {

        return ResponseEntity.ok(
                expenseService.updateExpense(id, expense)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(
            @PathVariable Long id) {

        expenseService.deleteExpense(id);
        return ResponseEntity.ok("Expense deleted successfully");
    }

    @GetMapping("/total")
    public ResponseEntity<Double> getTotalExpense() {
        return ResponseEntity.ok(
                expenseService.getTotalExpense()
        );
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(
                expenseService.getAllCategories()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<Expense>> searchExpenses(
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        List<Expense> result = expenseService.searchExpenses(start, end, categories);
        return ResponseEntity.ok(result);
    }



    @GetMapping("/category/total")
    public ResponseEntity<List<CategoryExpenseDTO>> getCategoryTotals() {
        return ResponseEntity.ok(
                expenseService.getCategoryWiseExpense()
        );
    }

    @GetMapping("/category/total/range")
    public ResponseEntity<List<CategoryExpenseDTO>> getCategoryTotalsBetween(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end) {

        return ResponseEntity.ok(
                expenseService.getCategoryWiseExpenseBetween(start, end)
        );
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlyExpenseDTO>> getMonthlyExpense() {
        return ResponseEntity.ok(
                expenseService.getMonthlyExpense()
        );
    }

    @GetMapping("/budget/status")
    public ResponseEntity<BudgetStatusDTO> getBudgetStatus(
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                expenseService.getBudgetStatus(year, month)
        );
    }
}
