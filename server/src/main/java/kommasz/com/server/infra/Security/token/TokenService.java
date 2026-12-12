package kommasz.com.server.infra.Security.token;

import java.util.Optional;

public interface TokenService {
    <T> String generate( T payload) ;
    Boolean verify (String token);
    <T>Optional<T> decode(String token);
}
