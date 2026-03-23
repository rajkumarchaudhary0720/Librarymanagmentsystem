package org.example.librarymanagementsystem.repository;

import org.example.librarymanagementsystem.model.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findAllByOrderByIssueDateDesc();

    List<IssueRecord> findByReturnedFalseOrderByDueDateAsc();

    List<IssueRecord> findByUserIdOrderByIssueDateDesc(Long userId);
}
