package com.nexostock.backend.iam.infrastructure.notifications;

import com.nexostock.backend.iam.application.internal.outboundservices.notifications.PasswordResetNotifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
        name = "app.password-reset.delivery",
        havingValue = "smtp"
)
public class SmtpPasswordResetNotifier implements PasswordResetNotifier {

    private final JavaMailSender mail;
    private final String from;
    private final String frontendBaseUrl;

    public SmtpPasswordResetNotifier(
            JavaMailSender mail,
            @Value("${app.notifications.from}") String from,
            @Value("${app.frontend.base-url}") String frontendBaseUrl) {
        this.mail = mail;
        this.from = from;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    public void sendResetLink(String email, String rawToken) {

        String baseUrl = frontendBaseUrl.replaceAll("/+$", "");
        String resetUrl = baseUrl + "/reset-password?token=" + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Recuperacion de contrasena - SMARTSTOCK");

        message.setText(
                "Hola,\n\n"
                + "Recibimos una solicitud para restablecer tu contrasena "
                + "de SMARTSTOCK.\n\n"
                + "Para continuar, ingresa al siguiente enlace:\n\n"
                + resetUrl + "\n\n"
                + "Este enlace es valido durante 1 hora y solo puede utilizarse una vez.\n\n"
                + "Si no solicitaste este cambio, puedes ignorar este correo.\n\n"
                + "Equipo SMARTSTOCK"
        );

        mail.send(message);
    }
}