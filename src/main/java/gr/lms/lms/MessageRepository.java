package gr.lms.lms;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);

    List<Message> findBySenderEmailOrderByCreatedAtDesc(String senderEmail);

    long countByRecipientEmailAndReadFlagFalse(String recipientEmail);
}
