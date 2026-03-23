package org.example.librarymanagementsystem.service;

import org.example.librarymanagementsystem.dto.IssueRecordForm;
import org.example.librarymanagementsystem.model.Book;
import org.example.librarymanagementsystem.model.IssueRecord;
import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.repository.IssueRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class IssueRecordService {

    private final IssueRecordRepository issueRecordRepository;
    private final BookService bookService;
    private final UserService userService;

    public IssueRecordService(IssueRecordRepository issueRecordRepository, BookService bookService, UserService userService) {
        this.issueRecordRepository = issueRecordRepository;
        this.bookService = bookService;
        this.userService = userService;
    }

    public List<IssueRecord> findAll() {
        return issueRecordRepository.findAllByOrderByIssueDateDesc();
    }

    public List<IssueRecord> findForUser(Long userId) {
        return issueRecordRepository.findByUserIdOrderByIssueDateDesc(userId);
    }

    public IssueRecord findById(Long id) {
        return issueRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found"));
    }

    @Transactional
    public IssueRecord issueBook(IssueRecordForm form) {
        Book book = bookService.findById(form.getBookId());
        User user = userService.findById(form.getUserId());

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalArgumentException("No copies available for issue");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        IssueRecord issueRecord = IssueRecord.builder()
                .book(book)
                .user(user)
                .issueDate(LocalDate.now())
                .dueDate(form.getDueDate())
                .returned(false)
                .build();

        return issueRecordRepository.save(issueRecord);
    }

    @Transactional
    public void returnBook(Long issueRecordId) {
        IssueRecord issueRecord = findById(issueRecordId);
        if (issueRecord.isReturned()) {
            return;
        }

        issueRecord.setReturned(true);
        issueRecord.setReturnDate(LocalDate.now());
        Book book = issueRecord.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
    }

    public long count() {
        return issueRecordRepository.count();
    }

    public long countActiveIssues() {
        return issueRecordRepository.findByReturnedFalseOrderByDueDateAsc().size();
    }
}
