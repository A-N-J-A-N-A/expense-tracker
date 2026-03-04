package com.expensetracker.backend.service;

import com.expensetracker.backend.dto.BudgetStatusDTO;
import com.expensetracker.backend.dto.CategoryExpenseDTO;
import com.expensetracker.backend.dto.MonthlyExpenseDTO;
import com.expensetracker.backend.entity.Expense;
import com.expensetracker.backend.repository.ExpenseRepository;
import com.expensetracker.backend.specification.ExpenseSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository repository;

    @Value("${app.budget.monthly:5000}")
    private double monthlyBudget;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Expense addExpense(Expense expense) {
        return repository.save(expense);
    }

    public List<Expense> getAllExpenses() {
        return repository.findAll();
    }

    public void deleteExpense(Long id) {
        repository.deleteById(id);
    }

    public Expense updateExpense(Long id, Expense updatedExpense) {
        Expense existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        existing.setAmount(updatedExpense.getAmount());
        existing.setCategory(updatedExpense.getCategory());
        existing.setDescription(updatedExpense.getDescription());
        existing.setDate(updatedExpense.getDate());

        return repository.save(existing);
    }

    public Double getTotalExpense() {
        Double total = repository.getTotalExpense();
        return total != null ? total : 0.0;
    }

    public List<String> getAllCategories() {
        return repository.findDistinctCategories();
    }

    public List<CategoryExpenseDTO> getCategoryWiseExpense() {
        return repository.getCategoryWiseExpense();
    }

    public List<CategoryExpenseDTO> getCategoryWiseExpenseBetween(
            LocalDate start,
            LocalDate end) {
        return repository.getCategoryWiseExpenseBetween(start, end);
    }

    public List<MonthlyExpenseDTO> getMonthlyExpense() {
        return repository.getMonthlyExpense();
    }

    public List<Expense> searchExpenses(LocalDate start, LocalDate end, List<String> categories) {
        Specification<Expense> spec = Specification.where(ExpenseSpecification.dateBetween(start, end))
                .and(ExpenseSpecification.hasCategories(categories));
        return repository.findAll(ExpenseSpecification.searchExpenses(start, end, categories));

    }

    public BudgetStatusDTO getBudgetStatus(int year, int month) {

        Double totalExpense =
                repository.getTotalExpenseByMonth(year, month);

        if (totalExpense == null) totalExpense = 0.0;

        boolean exceeded = totalExpense > monthlyBudget;
        double overBy = exceeded ? totalExpense - monthlyBudget : 0;

        List<BudgetStatusDTO.CategoryAmount> topCategories =
                exceeded
                        ? repository.findCategoryTotalsByMonth(year, month)
                        .stream()
                        .map(dto -> new BudgetStatusDTO.CategoryAmount(
                                dto.getCategory(), dto.getTotal()))
                        .toList()
                        : List.of();

        return new BudgetStatusDTO(
                year,
                month,
                monthlyBudget,
                totalExpense,
                exceeded,
                overBy,
                topCategories
        );
    }
}
