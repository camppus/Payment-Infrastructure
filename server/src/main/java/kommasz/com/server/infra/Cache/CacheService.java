package kommasz.com.server.infra.Cache;

import java.util.Optional;

public interface CacheService {
    <T> void set( String key , T payload) ;
    void delete(String key);
    <T>Optional<T> get(String key);
}
