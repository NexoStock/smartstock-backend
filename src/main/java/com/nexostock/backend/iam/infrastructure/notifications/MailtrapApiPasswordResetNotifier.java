package com.nexostock.backend.iam.infrastructure.notifications;

import com.nexostock.backend.iam.application.internal.outboundservices.notifications.PasswordResetNotifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(
        name = "app.password-reset.delivery",
        havingValue = "mailtrap-api"
)
public class MailtrapApiPasswordResetNotifier
        implements PasswordResetNotifier {

    private final RestClient restClient;
    private final String apiUrl;
    private final String apiToken;
    private final String from;
    private final String frontendBaseUrl;

    public MailtrapApiPasswordResetNotifier(
            @Value("${MAILTRAP_API_URL}") String apiUrl,
            @Value("${MAILTRAP_API_TOKEN}") String apiToken,
            @Value("${app.notifications.from:hello@example.com}") String from,
            @Value("${APP_FRONTEND_BASEURL:http://localhost:4200}") String frontendBaseUrl) {

        this.restClient = RestClient.create();
        this.apiUrl = apiUrl;
        this.apiToken = apiToken;
        this.from = from;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    public void sendResetLink(String email, String rawToken) {

        String baseUrl = frontendBaseUrl.replaceAll("/+$", "");

        String resetUrl = baseUrl
                + "/reset-password?token="
                + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);

        Map<String, Object> payload = Map.of(
                "from", Map.of(
                        "email", from,
                        "name", "SMARTSTOCK"
                ),
                "to", List.of(
                        Map.of("email", email)
                ),
                "subject", "Recuperación de contraseña - SMARTSTOCK",
                "text",
                "Hola,\n\n"
                + "Recibimos una solicitud para restablecer tu contraseña "
                + "de SMARTSTOCK.\n\n"
                + "Para continuar, ingresa al siguiente enlace:\n\n"
                + resetUrl + "\n\n"
                + "Este enlace es válido durante 1 hora "
                + "y solo puede utilizarse una vez.\n\n"
                + "Si no solicitaste este cambio, puedes ignorar este correo.\n\n"
                + "Equipo SMARTSTOCK",
                "category", "Password Reset"
        );

        restClient.post()
                .uri(apiUrl)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiToken
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}