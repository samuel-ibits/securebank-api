package com.securebank.notification;

import com.securebank.common.ApiException;
import com.securebank.notification.dto.NotificationResponse;
import com.securebank.security.CurrentUser;
import com.securebank.user.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;
    private final CurrentUser currentUser;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public NotificationService(NotificationRepository repository,
                               CurrentUser currentUser,
                               RabbitTemplate rabbitTemplate,
                               @Value("${securebank.messaging.notification-exchange}") String exchange,
                               @Value("${securebank.messaging.notification-routing-key}") String routingKey) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Transactional
    public Notification notify(AppUser user, String type, String title, String message) {
        Notification notification = repository.save(new Notification(user, type, title, message));
        log.info("Notification for user {}: {} - {}", user.getId(), title, message);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, Map.of(
                    "userId", user.getId().toString(),
                    "type", type,
                    "title", title,
                    "message", message
            ));
        } catch (AmqpException ex) {
            log.warn("Notification broker publish failed; database record persisted. reason={}", ex.getMessage());
        }
        return notification;
    }

    public Page<NotificationResponse> list(Pageable pageable) {
        return repository.findByUserId(currentUser.id(), pageable).map(NotificationResponse::from);
    }

    @Transactional
    public NotificationResponse markRead(UUID id) {
        Notification notification = repository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTIFICATION_NOT_FOUND", "Notification not found"));
        notification.markRead();
        return NotificationResponse.from(notification);
    }
}
