package kommasz.com.server.modules.users.domain.objectValues;

import kommasz.com.server.shared.Entities.ObjectValues;

import java.util.regex.Pattern;

public class Password extends ObjectValues<String> {

    private final Pattern PasswordRegexPattern = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );

    public Password(String value) {
        super(value);
        this.validate(value);
    }

    private Password(String value, boolean fromPersistence) {
        super(value);
    }

    public static Password fromPersistence(String hashedValue) {
        if (hashedValue == null || hashedValue.isBlank()) {
            throw new RuntimeException("Hash da password inválido");
        }
        return new Password(hashedValue, true);
    }

    public void validate(String password) {
        if (password == null || password.isBlank() || !this.PasswordRegexPattern.matcher(password).matches()) {
            throw new RuntimeException("Password inválida: mínimo 8 caracteres, 1 maiúscula, 1 minúscula, 1 número e 1 especial");
        }
    }
}
