package kommasz.com.server.shared.ObjectValues;

import kommasz.com.server.shared.Entities.ObjectValues;
import java.util.UUID;

public class Id extends ObjectValues<String> {

    public Id(String value) {
        super(value);
        this.validate(value);
    }

    private void  validate(String value) {
        try {
            UUID.fromString(value);
        } catch (Exception e) {
            throw new RuntimeException("ID inválido");
        }
    }

    public  static  Id generate() {
        return  new Id(UUID.randomUUID().toString());
    }
}
