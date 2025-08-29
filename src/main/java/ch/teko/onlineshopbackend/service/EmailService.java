package ch.teko.onlineshopbackend.service;


import ch.teko.onlineshopbackend.config.properties.EmailProperties;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class EmailService {

    private JavaMailSender mailSender;
    private final EmailProperties props;

    @Async
    public void sendOrderConfirmation(String toEmail, String subject, String body) {
        var msg = new SimpleMailMessage();
        msg.setFrom(props.getFrom());
        msg.setTo(toEmail != null ? toEmail : props.getTo());
        msg.setSubject(subject);
        msg.setText(body);
        try {
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("E-Mail konnte nicht versendet werden: {}", e.getMessage());
        }
    }
}
