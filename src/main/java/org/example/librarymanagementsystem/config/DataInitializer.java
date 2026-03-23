package org.example.librarymanagementsystem.config;

import org.example.librarymanagementsystem.model.Author;
import org.example.librarymanagementsystem.model.Book;
import org.example.librarymanagementsystem.model.Role;
import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.repository.AuthorRepository;
import org.example.librarymanagementsystem.repository.BookRepository;
import org.example.librarymanagementsystem.repository.RoleRepository;
import org.example.librarymanagementsystem.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository,
                               UserRepository userRepository,
                               AuthorRepository authorRepository,
                               BookRepository bookRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepository.count() > 0) {
                return;
            }

            Role adminRole = roleRepository.save(Role.builder().name("ADMIN").build());
            Role librarianRole = roleRepository.save(Role.builder().name("LIBRARIAN").build());
            Role memberRole = roleRepository.save(Role.builder().name("MEMBER").build());

            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .active(true)
                    .roles(Set.of(adminRole))
                    .build());

            userRepository.save(User.builder()
                    .username("librarian")
                    .password(passwordEncoder.encode("lib123"))
                    .fullName("Main Librarian")
                    .active(true)
                    .roles(Set.of(librarianRole))
                    .build());

            userRepository.save(User.builder()
                    .username("member")
                    .password(passwordEncoder.encode("member123"))
                    .fullName("Default Member")
                    .active(true)
                    .roles(Set.of(memberRole))
                    .build());

            Author author1 = authorRepository.save(Author.builder()
                    .name("George Orwell")
                    .biography("English novelist, essayist, and critic.")
                    .build());

            Author author2 = authorRepository.save(Author.builder()
                    .name("Jane Austen")
                    .biography("English novelist known for social commentary.")
                    .build());

            bookRepository.save(Book.builder()
                    .title("1984")
                    .isbn("9780451524935")
                    .author(author1)
                    .totalCopies(6)
                    .availableCopies(6)
                    .build());

            bookRepository.save(Book.builder()
                    .title("Pride and Prejudice")
                    .isbn("9781503290563")
                    .author(author2)
                    .totalCopies(4)
                    .availableCopies(4)
                    .build());
        };
    }
}
