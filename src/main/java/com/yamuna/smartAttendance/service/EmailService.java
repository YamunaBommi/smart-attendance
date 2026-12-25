package com.yamuna.smartAttendance.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled}") boolean enabled,
                        @Value("${spring.mail.username}") String from) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    @Async
    public void sendLowAttendanceAlert(String to, String name, String course, double percentage) {
        String text = "Hi " + name + ",\n\nYour attendance in " + course + " is "
                + percentage + "%, which is below the required 75%.\n"
                + "Please attend upcoming classes.\n\nSmart Attendance";

        if (!enabled) {
            System.out.println("[EMAIL DISABLED] To: " + to + "\n" + text);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject("Low attendance alert: " + course);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Could not send email to " + to + ": " + e.getMessage());
        }
    }
}