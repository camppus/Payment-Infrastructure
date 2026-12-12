package kommasz.com.server.infra.Cache.providers;


import kommasz.com.server.infra.Cache.CacheService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Primary
public class RedisProvider implements CacheService {

    @Override
    public <T> void set(String key, T payload) {

    }

    @Override
    public void delete(String key) {

    }

    @Override
    public <T> Optional<T> get(String key) {
        return Optional.empty();
    }
}
