package kommasz.com.server.infra.Security.encripter;

public interface EncriptService {
    String encript (String plainText) ;
    String decript (String cipherText);
}
