package com.nexostock.backend.alerts.infrastructure.notifications;

import com.nexostock.backend.alerts.domain.model.aggregates.OutboundMessage;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "app.notifications.enabled", havingValue = "true")
@ConditionalOnProperty(name = "app.notifications.delivery", havingValue = "mailtrap-api")
public class MailtrapApiAlertEmailSender implements NotificationSender {

    private final RestClient restClient = RestClient.create();
    private final String apiUrl;
    private final String apiToken;
    private final String from;

    public MailtrapApiAlertEmailSender(
            @Value("${MAILTRAP_API_URL}") String apiUrl,
            @Value("${MAILTRAP_API_TOKEN}") String apiToken,
            @Value("${app.notifications.from}") String from) {
        this.apiUrl = apiUrl;
        this.apiToken = apiToken;
        this.from = from;
    }

    @Override
    public boolean supports(String channel) {
        return "email".equals(channel);
    }

    @Override
    public void send(OutboundMessage message) {
        Map<String, Object> payload = Map.of(
                "from", Map.of(
                        "email", from,
                        "name", "SMARTSTOCK"
                ),
                "to", List.of(
                        Map.of("email", message.getDestination())
                ),
                "subject", message.getSubject(),
                "text", message.getContent(),
                "category", "Stock Alert"
        );

        restClient.post()
                .uri(apiUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}