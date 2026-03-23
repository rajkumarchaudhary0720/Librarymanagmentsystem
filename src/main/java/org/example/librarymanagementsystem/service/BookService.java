package org.example.librarymanagementsystem.service;

import org.example.librarymanagementsystem.dto.BookForm;
import org.example.librarymanagementsystem.model.Author;
import org.example.librarymanagementsystem.model.Book;
import org.example.librarymanagementsystem.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorService authorService;

    public BookService(BookRepository bookRepository, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
    }

    public List<Book> findAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(keyword.trim());
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }

    public Book save(BookForm form) {
        if (form.getAvailableCopies() > form.getTotalCopies()) {
            throw new IllegalArgumentException("Available copies cannot exceed total copies");
        }

        Author author = authorService.findById(form.getAuthorId());
        Book book = form.getId() == null ? new Book() : findById(form.getId());
        book.setTitle(form.getTitle());
        book.setIsbn(form.getIsbn());
        book.setTotalCopies(form.getTotalCopies());
        book.setAvailableCopies(form.getAvailableCopies());
        book.setAuthor(author);
        return bookRepository.save(book);
    }

    public long count() {
        return bookRepository.count();
    }
}
