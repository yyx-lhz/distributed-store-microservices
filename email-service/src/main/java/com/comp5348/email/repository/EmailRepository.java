package com.comp5348.email.repository;

import com.comp5348.email.entity.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {

    List<Email> findByRecipientEmail(String recipientEmail);

    List<Email> findByStatus(Email.EmailStatus status);

    List<Email> findBySentAtBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(Email.EmailStatus status);
}
