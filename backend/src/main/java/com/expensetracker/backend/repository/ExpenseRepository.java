package com.expensetracker.backend.repository;

import com.expensetracker.backend.dto.CategoryExpenseDTO;
import com.expensetracker.backend.dto.MonthlyExpenseDTO;
import com.expensetracker.backend.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends
        JpaRepository<Expense, Long>,
        JpaSpecificationExecutor<Expense> {

    // Find expenses between dates
    List<Expense> findByDateBetween(LocalDate start, LocalDate end);

    // Find expenses by category
    List<Expense> findByCategory(String category);

    // Unique categories for checkbox filters
    @Query("SELECT DISTINCT e.category FROM Expense e ORDER BY e.category")
    List<String> findDistinctCategories();

    // Category-wise total expense
    @Query("""
        SELECT new com.expensetracker.backend.dto.CategoryExpenseDTO(
            e.category, SUM(e.amount)
        )
        FROM Expense e
        GROUP BY e.category
    """)
    List<CategoryExpenseDTO> getCategoryWiseExpense();

    // Monthly total expense
    @Query("""
        SELECT new com.expensetracker.backend.dto.MonthlyExpenseDTO(
            YEAR(e.date), MONTH(e.date), SUM(e.amount)
        )
        FROM Expense e
        GROUP BY YEAR(e.date), MONTH(e.date)
        ORDER BY YEAR(e.date), MONTH(e.date)
    """)
    List<MonthlyExpenseDTO> getMonthlyExpense();

    // Category-wise totals in date range
    @Query("""
        SELECT new com.expensetracker.backend.dto.CategoryExpenseDTO(
            e.category, SUM(e.amount)
        )
        FROM Expense e
        WHERE e.date BETWEEN :start AND :end
        GROUP BY e.category
    """)
    List<CategoryExpenseDTO> getCategoryWiseExpenseBetween(
            LocalDate start,
            LocalDate end
    );

    // Total expense
    @Query("SELECT SUM(e.amount) FROM Expense e")
    Double getTotalExpense();

    // Monthly category totals for budget feature
    @Query("""
        SELECT new com.expensetracker.backend.dto.CategoryExpenseDTO(
            e.category, SUM(e.amount)
        )
        FROM Expense e
        WHERE YEAR(e.date) = :year AND MONTH(e.date) = :month
        GROUP BY e.category
        ORDER BY SUM(e.amount) DESC
    """)
    List<CategoryExpenseDTO> findCategoryTotalsByMonth(int year, int month);

    // Monthly total expense for budget (DB level)
    @Query("""
        SELECT SUM(e.amount)
        FROM Expense e
        WHERE YEAR(e.date) = :year AND MONTH(e.date) = :month
    """)
    Double getTotalExpenseByMonth(int year, int month);
}
