package org.example.librarymanagementsystem.controller;

import jakarta.validation.Valid;
import org.example.librarymanagementsystem.dto.BookForm;
import org.example.librarymanagementsystem.model.Book;
import org.example.librarymanagementsystem.service.AuthorService;
import org.example.librarymanagementsystem.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;

    public BookController(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    @GetMapping("/books")
    public String listBooks(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("books", bookService.findAll(keyword));
        model.addAttribute("keyword", keyword);
        return "books/list";
    }

    @GetMapping("/books/new")
    public String createBookForm(Model model) {
        populateForm(model, new BookForm());
        return "books/form";
    }

    @GetMapping("/books/{id}/edit")
    public String editBookForm(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        BookForm form = new BookForm();
        form.setId(book.getId());
        form.setTitle(book.getTitle());
        form.setIsbn(book.getIsbn());
        form.setTotalCopies(book.getTotalCopies());
        form.setAvailableCopies(book.getAvailableCopies());
        form.setAuthorId(book.getAuthor().getId());
        populateForm(model, form);
        return "books/form";
    }

    @PostMapping("/books")
    public String saveBook(@Valid @ModelAttribute("bookForm") BookForm form,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateForm(model, form);
            return "books/form";
        }

        try {
            bookService.save(form);
            redirectAttributes.addFlashAttribute("successMessage", "Book saved successfully.");
            return "redirect:/books";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("bookError", ex.getMessage());
            populateForm(model, form);
            return "books/form";
        }
    }

    private void populateForm(Model model, BookForm form) {
        model.addAttribute("bookForm", form);
        model.addAttribute("authors", authorService.findAll());
    }
}
