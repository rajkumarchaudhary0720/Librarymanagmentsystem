package org.example.librarymanagementsystem.controller;

import org.example.librarymanagementsystem.model.Author;
import org.example.librarymanagementsystem.service.AuthorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping("/authors")
    public String listAuthors(Model model) {
        model.addAttribute("authors", authorService.findAll());
        return "authors/list";
    }

    @GetMapping("/authors/new")
    public String createAuthorForm(Model model) {
        model.addAttribute("author", new Author());
        return "authors/form";
    }

    @GetMapping("/authors/{id}/edit")
    public String editAuthorForm(@PathVariable Long id, Model model) {
        model.addAttribute("author", authorService.findById(id));
        return "authors/form";
    }

    @PostMapping("/authors")
    public String saveAuthor(@ModelAttribute("author") Author author,
                             RedirectAttributes redirectAttributes) {
        if (author.getName() == null || author.getName().isBlank()) {
            return "authors/form";
        }

        authorService.save(author);
        redirectAttributes.addFlashAttribute("successMessage", "Author saved successfully.");
        return "redirect:/authors";
    }
}
