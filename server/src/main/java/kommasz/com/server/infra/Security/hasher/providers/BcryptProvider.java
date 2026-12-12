package kommasz.com.server.infra.Security.hasher.providers;


import kommasz.com.server.infra.Security.hasher.HasherService;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

@Primary
@Component("bcrypt")
public class BcryptProvider  implements HasherService  {
    @Override
    public String hash(String plainText) {
        return BCrypt.hashpw(plainText , BCrypt.gensalt(10));
    }

    @Override
    public Boolean verify(String plainText, String hasher) {
        return BCrypt.checkpw(plainText, hasher);
    }
}
