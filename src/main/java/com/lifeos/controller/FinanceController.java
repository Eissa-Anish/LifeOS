package com.lifeos.controller;

import com.lifeos.model.TransactionType;
import com.lifeos.service.FinanceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/finance")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @GetMapping
    public String finance(Model model) {
        model.addAttribute("activePage", "finance");
        model.addAttribute("pageTitle", "Finance & Budgeting");
        model.addAttribute("transactions", financeService.getAllTransactions());
        model.addAttribute("totalIncome", financeService.calculateTotalIncome());
        model.addAttribute("totalExpenses", financeService.calculateTotalExpenses());
        model.addAttribute("netBalance", financeService.calculateNetBalance());
        model.addAttribute("transactionTypes", TransactionType.values());
        return "finance";
    }

    @PostMapping
    public String createTransaction(@RequestParam("title") String title,
                                    @RequestParam("amount") String amountStr,
                                    @RequestParam("type") TransactionType type,
                                    @RequestParam(value = "category", required = false) String category,
                                    @RequestParam(value = "transactionDate", required = false) String dateStr,
                                    RedirectAttributes ra) {
        try {
            BigDecimal amount = new BigDecimal(amountStr.trim());
            LocalDate date = (dateStr != null && !dateStr.isEmpty())
                ? LocalDate.parse(dateStr) : LocalDate.now();
            financeService.createTransaction(title, amount, type, category, date);
            ra.addFlashAttribute("successMessage", "Transaction added successfully.");
        } catch (NumberFormatException e) {
            ra.addFlashAttribute("errorMessage", "Invalid amount. Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/finance";
    }

    @PostMapping("/{id}/delete")
    public String deleteTransaction(@PathVariable Long id, RedirectAttributes ra) {
        if (financeService.deleteTransaction(id)) {
            ra.addFlashAttribute("successMessage", "Transaction deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Transaction not found.");
        }
        return "redirect:/finance";
    }
}
