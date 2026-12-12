package kommasz.com.server.infra.Security.hasher;

public interface HasherService {
    String hash(String plainText) ;
    Boolean verify(String plainText , String hasher);
}
