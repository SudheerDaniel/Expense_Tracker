package com.example.springbootmvcexample.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.springbootmvcexample.model.Budget;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {


    // find budget for a specific user, month and year
    Optional<Budget> findByUserIdAndMonthAndYear(Long userId, int month, int year);

    // delete budget for a specific user, month and year
    @Transactional
    void deleteByUserIdAndMonthAndYear(Long userId, int month, int year);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional 
    @Query(value = """
        INSERT INTO budget (user_id, month, year, budget_amount)
        VALUES (:userId, :month, :year, :amount)
        ON CONFLICT (user_id, month, year)
        DO UPDATE SET budget_amount = EXCLUDED.budget_amount
        """, nativeQuery = true)
    void upsertBudget(@Param("userId") Long userId,
                      @Param("month") int month,
                      @Param("year") int year,
                      @Param("amount") double amount);

}
