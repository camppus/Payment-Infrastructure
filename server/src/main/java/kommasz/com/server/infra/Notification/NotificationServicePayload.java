package kommasz.com.server.infra.Notification;

public record NotificationServicePayload(
        String to,
        String title,
        String message
) {
}
