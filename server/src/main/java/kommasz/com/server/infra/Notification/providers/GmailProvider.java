package kommasz.com.server.infra.Notification.providers;

import kommasz.com.server.infra.Notification.NotificationService;
import kommasz.com.server.infra.Notification.NotificationServicePayload;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;


@Component
@Primary
public class GmailProvider implements NotificationService {

    @Override
    public void send(NotificationServicePayload payload) {

    }
}
