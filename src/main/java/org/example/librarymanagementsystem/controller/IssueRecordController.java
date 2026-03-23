package org.example.librarymanagementsystem.controller;

import jakarta.validation.Valid;
import org.example.librarymanagementsystem.dto.IssueRecordForm;
import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.service.BookService;
import org.example.librarymanagementsystem.service.IssueRecordService;
import org.example.librarymanagementsystem.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class IssueRecordController {

    private final IssueRecordService issueRecordService;
    private final BookService bookService;
    private final UserService userService;

    public IssueRecordController(IssueRecordService issueRecordService, BookService bookService, UserService userService) {
        this.issueRecordService = issueRecordService;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping("/issues")
    public String listIssues(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName());
        boolean memberOnly = currentUser.getRoles().stream().allMatch(role -> "MEMBER".equals(role.getName()));

        model.addAttribute("issues", memberOnly
                ? issueRecordService.findForUser(currentUser.getId())
                : issueRecordService.findAll());
        model.addAttribute("memberOnly", memberOnly);
        return "issues/list";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @GetMapping("/issues/new")
    public String createIssueForm(Model model) {
        IssueRecordForm form = new IssueRecordForm();
        form.setDueDate(LocalDate.now().plusDays(14));
        populateForm(model, form);
        return "issues/form";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @PostMapping("/issues")
    public String saveIssue(@Valid @ModelAttribute("issueForm") IssueRecordForm form,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateForm(model, form);
            return "issues/form";
        }

        try {
            issueRecordService.issueBook(form);
            redirectAttributes.addFlashAttribute("successMessage", "Book issued successfully.");
            return "redirect:/issues";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("issueError", ex.getMessage());
            populateForm(model, form);
            return "issues/form";
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @PostMapping("/issues/{id}/return")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        issueRecordService.returnBook(id);
        redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully.");
        return "redirect:/issues";
    }

    private void populateForm(Model model, IssueRecordForm form) {
        model.addAttribute("issueForm", form);
        model.addAttribute("books", bookService.findAll().stream().filter(book -> book.getAvailableCopies() > 0).toList());
        model.addAttribute("users", userService.findActiveUsers());
    }
}
