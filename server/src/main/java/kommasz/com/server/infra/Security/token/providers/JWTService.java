package kommasz.com.server.infra.Security.token.providers;

import kommasz.com.server.infra.Security.token.TokenService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Primary
@Component
public class JWTService implements TokenService {

    @Override
    public <T> String generate(T payload) {
        return "";
    }

    @Override
    public Boolean verify(String token) {
        return null;
    }

    @Override
    public <T> Optional<T> decode(String token) {
        return Optional.empty();
    }
}
