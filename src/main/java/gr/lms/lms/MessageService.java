package gr.lms.lms;

import gr.lms.lms.dto.SendMessageRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public MessageService(MessageRepository messageRepository,
                          UserRepository userRepository,
                          CourseRepository courseRepository,
                          EnrollmentRepository enrollmentRepository,
                          ActivityLogService activityLogService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    public List<Message> getInbox(String userEmail) {
        return messageRepository.findByRecipientEmailOrderByCreatedAtDesc(userEmail);
    }

    public List<Message> getSent(String userEmail) {
        return messageRepository.findBySenderEmailOrderByCreatedAtDesc(userEmail);
    }

    public long getUnreadCount(String userEmail) {
        return messageRepository.countByRecipientEmailAndReadFlagFalse(userEmail);
    }

    public void markAsRead(Long messageId, String userEmail) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getRecipientEmail().equals(userEmail)) {
            throw new RuntimeException("You can only mark your own messages as read");
        }

        message.setReadFlag(true);
        messageRepository.save(message);
    }

    public List<Message> sendNormalMessage(String senderEmail, SendMessageRequest req) {
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        if (req.recipientEmails == null || req.recipientEmails.isEmpty()) {
            throw new RuntimeException("Please select at least one recipient");
        }

        if (req.subject == null || req.subject.isBlank()) {
            throw new RuntimeException("Subject is required");
        }

        if (req.body == null || req.body.isBlank()) {
            throw new RuntimeException("Message body is required");
        }

        List<Message> savedMessages = new ArrayList<>();

        for (String recipientEmail : req.recipientEmails) {
            User recipient = userRepository.findByEmail(recipientEmail)
                    .orElseThrow(() -> new RuntimeException("Recipient not found: " + recipientEmail));

            validateMessagingRules(sender, recipient);

            Message message = new Message(
                    senderEmail,
                    recipientEmail,
                    req.subject,
                    req.body,
                    false,
                    false,
                    LocalDateTime.now()
            );

            savedMessages.add(messageRepository.save(message));
        }

        activityLogService.log(
                senderEmail,
                "MESSAGE_SEND",
                "Sent message to " + req.recipientEmails.size() + " recipient(s)",
                null
        );

        return savedMessages;
    }

    public List<Message> sendSupportToAdmins(String senderEmail, SendMessageRequest req) {
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        if (req.subject == null || req.subject.isBlank()) {
            throw new RuntimeException("Subject is required");
        }

        if (req.body == null || req.body.isBlank()) {
            throw new RuntimeException("Message body is required");
        }

        List<User> allUsers = userRepository.findAll();
        List<User> admins = allUsers.stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .toList();

        if (admins.isEmpty()) {
            throw new RuntimeException("No admin account found");
        }

        List<Message> savedMessages = new ArrayList<>();

        for (User admin : admins) {
            Message message = new Message(
                    senderEmail,
                    admin.getEmail(),
                    req.subject,
                    req.body,
                    false,
                    true,
                    LocalDateTime.now()
            );

            savedMessages.add(messageRepository.save(message));
        }

        activityLogService.log(
                senderEmail,
                "SUPPORT_REQUEST",
                "Sent support request to admin",
                null
        );

        return savedMessages;
    }

    private void validateMessagingRules(User sender, User recipient) {
        if (sender.getRole() == Role.INSTRUCTOR) {
            if (recipient.getRole() != Role.STUDENT) {
                throw new RuntimeException("Instructor can only message students");
            }

            List<Course> myCourses = courseRepository.findByCreatedByEmail(sender.getEmail());

            boolean allowed = false;
            for (Course course : myCourses) {
                if (enrollmentRepository.existsByStudentEmailAndCourse(recipient.getEmail(), course)) {
                    allowed = true;
                    break;
                }
            }

            if (!allowed) {
                throw new RuntimeException("Instructor can only message students enrolled in their courses");
            }

            return;
        }

        if (sender.getRole() == Role.STUDENT) {
            if (recipient.getRole() != Role.INSTRUCTOR) {
                throw new RuntimeException("Student can only message one instructor");
            }

            List<Enrollment> enrollments = enrollmentRepository.findByStudentEmail(sender.getEmail());

            boolean allowed = false;
            for (Enrollment enrollment : enrollments) {
                Course course = enrollment.getCourse();
                if (course.getCreatedByEmail().equals(recipient.getEmail())) {
                    allowed = true;
                    break;
                }
            }

            if (!allowed) {
                throw new RuntimeException("Student can only message instructors of enrolled courses");
            }

            return;
        }

        if (sender.getRole() == Role.ADMIN) {
            return;
        }

        throw new RuntimeException("Messaging rule not allowed");
    }
}
