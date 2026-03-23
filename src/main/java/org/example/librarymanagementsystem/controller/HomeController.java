package org.example.librarymanagementsystem.controller;

import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.service.AuthorService;
import org.example.librarymanagementsystem.service.BookService;
import org.example.librarymanagementsystem.service.IssueRecordService;
import org.example.librarymanagementsystem.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final UserService userService;
    private final IssueRecordService issueRecordService;

    public HomeController(BookService bookService,
                          AuthorService authorService,
                          UserService userService,
                          IssueRecordService issueRecordService) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.userService = userService;
        this.issueRecordService = issueRecordService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName());
        boolean memberOnly = currentUser.getRoles().stream().allMatch(role -> "MEMBER".equals(role.getName()));

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("bookCount", bookService.count());
        model.addAttribute("authorCount", authorService.count());
        model.addAttribute("userCount", userService.count());
        model.addAttribute("activeIssueCount", issueRecordService.countActiveIssues());
        model.addAttribute("recentBooks", bookService.findAll().stream().limit(5).toList());
        model.addAttribute("issueRecords", memberOnly
                ? issueRecordService.findForUser(currentUser.getId())
                : issueRecordService.findAll().stream().limit(8).toList());
        model.addAttribute("memberOnly", memberOnly);
        return "dashboard";
    }
}
