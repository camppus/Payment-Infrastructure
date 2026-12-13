package kommasz.com.server.modules.users.domain.mappers;

import kommasz.com.server.modules.users.domain.entities.PublicUser;
import kommasz.com.server.modules.users.domain.entities.User;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class UserMapper {

    public PublicUser toPublic(User user) {
        return  new PublicUser(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive(),
                user.getCreatedAt(),
                user.getUpdated().orElse(Instant.now())
        );
    }
}
