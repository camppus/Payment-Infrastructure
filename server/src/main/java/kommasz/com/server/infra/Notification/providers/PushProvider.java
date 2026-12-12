package kommasz.com.server.infra.Notification.providers;

import kommasz.com.server.infra.Notification.NotificationService;
import kommasz.com.server.infra.Notification.NotificationServicePayload;
import org.springframework.stereotype.Component;

@Component
public class PushProvider implements NotificationService {
    @Override
    public void send(NotificationServicePayload payload) {

    }
}
