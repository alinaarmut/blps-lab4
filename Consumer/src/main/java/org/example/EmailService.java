package org.example;



import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    private void sendEmail(String toEmail, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("alina.armun@gmail.com");
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
    /*
    public void sendBookingNotification(String toEmail, String bookingId, String title, String description) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("alina.armun@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Новое бронирование #" + bookingId);
        message.setText("Здравствуйте! 🛏У вас новое бронирование  " + title +
                ". Номер бронирования: " + bookingId + "  💬Описание: " + description);

        mailSender.send(message);
    }
*/
    public void sendBookingNotification(String toEmail, String bookingId, String title, String description) {
        String subject = "Новое бронирование #" + bookingId;
        String text = "Здравствуйте! 🛏 У вас новое бронирование: " + title +
                ".\nНомер бронирования: " + bookingId +
                "\n💬 Описание: " + description;
        sendEmail(toEmail, subject, text);
    }
    public void sendBookingCancellation(String toEmail, String bookingId) {
        String subject = "Бронирование #" + bookingId + " отменено";
        String text = "Ваше бронирование #" + bookingId + " было отменено.";
        sendEmail(toEmail, subject, text);
    }

}
