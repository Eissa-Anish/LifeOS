package com.lifeos.controller;

import com.lifeos.service.JournalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/journal")
public class JournalController {

    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @GetMapping
    public String journal(Model model) {
        model.addAttribute("activePage", "journal");
        model.addAttribute("pageTitle", "Personal Journal");
        model.addAttribute("entries", journalService.getAllEntries());
        model.addAttribute("today", LocalDate.now().toString());
        return "journal";
    }

    @PostMapping
    public String createEntry(@RequestParam("title") String title,
                               @RequestParam(value = "content", required = false) String content,
                               @RequestParam(value = "mood", required = false) String mood,
                               @RequestParam(value = "entryDate", required = false) String dateStr,
                               RedirectAttributes ra) {
        try {
            LocalDate entryDate = (dateStr != null && !dateStr.isEmpty()) ? LocalDate.parse(dateStr) : LocalDate.now();
            journalService.createEntry(title, content, mood, entryDate);
            ra.addFlashAttribute("successMessage", "Journal entry saved.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/journal";
    }

    @PostMapping("/{id}/delete")
    public String deleteEntry(@PathVariable Long id, RedirectAttributes ra) {
        if (journalService.deleteEntry(id)) {
            ra.addFlashAttribute("successMessage", "Entry deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Entry not found.");
        }
        return "redirect:/journal";
    }
}
