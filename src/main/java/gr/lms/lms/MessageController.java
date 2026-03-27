package gr.lms.lms;

import gr.lms.lms.dto.SendMessageRequest;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/inbox")
    public List<Message> getInbox(Authentication auth) {
        return messageService.getInbox(auth.getName());
    }

    @GetMapping("/sent")
    public List<Message> getSent(Authentication auth) {
        return messageService.getSent(auth.getName());
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(Authentication auth) {
        return messageService.getUnreadCount(auth.getName());
    }

    @PutMapping("/{messageId}/read")
    public void markAsRead(@PathVariable Long messageId, Authentication auth) {
        messageService.markAsRead(messageId, auth.getName());
    }

    @PostMapping("/send")
    public List<Message> sendMessage(@RequestBody SendMessageRequest req, Authentication auth) {
        return messageService.sendNormalMessage(auth.getName(), req);
    }

    @PostMapping("/support")
    public List<Message> sendSupport(@RequestBody SendMessageRequest req, Authentication auth) {
        return messageService.sendSupportToAdmins(auth.getName(), req);
    }
}
