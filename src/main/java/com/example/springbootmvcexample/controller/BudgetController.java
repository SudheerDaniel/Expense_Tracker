package com.example.springbootmvcexample.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.springbootmvcexample.model.Budget;
import com.example.springbootmvcexample.service.BudgetService;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    // set or update budget for a given month and year
    @PutMapping
    public ResponseEntity<Budget> setBudget(
            @RequestParam @Min(1) @Max(12)int month,
            @RequestParam @Min(2000) @Max(2100)int year,
            @RequestParam @Positive @DecimalMax("1000000000") double budgetAmount) {
        Budget budget = budgetService.setBudget(month, year, budgetAmount);
        return ResponseEntity.ok(budget);
    }

    // get budget for a given month and year
    @GetMapping
    public ResponseEntity<Budget> getBudget(
            @RequestParam @Min(1) @Max(12) int month,
            @RequestParam @Min(2000) @Max(2100) int year) {
        Optional<Budget> budget = budgetService.getBudget(month, year);
        // return 200 with budget if found, 204 no content if not set
        return budget.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
    }

    // delete budget for a given month and year
   @DeleteMapping
   public ResponseEntity<Void> deleteBudget(
           @RequestParam @Min(1) @Max(12) int month,
           @RequestParam @Min(2000) @Max(2100) int year) {
       budgetService.deleteBudget(month, year);
       return ResponseEntity.noContent().build();
   }
}
