package kommasz.com.server.infra.Security.encripter.provider;

import kommasz.com.server.infra.Security.encripter.EncriptService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;


@Component
@Primary
public class AESProvider  implements EncriptService {
    @Override
    public String encript(String plainText) {
        return "";
    }

    @Override
    public String decript(String cipherText) {
        return "";
    }
}
