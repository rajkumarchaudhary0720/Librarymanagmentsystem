package org.example.librarymanagementsystem.service;

import org.example.librarymanagementsystem.model.Author;
import org.example.librarymanagementsystem.repository.AuthorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    public Author findById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));
    }

    public Author save(Author author) {
        return authorRepository.save(author);
    }

    public long count() {
        return authorRepository.count();
    }
}
