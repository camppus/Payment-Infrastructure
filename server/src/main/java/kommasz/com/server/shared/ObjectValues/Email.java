package kommasz.com.server.shared.ObjectValues;

import kommasz.com.server.shared.Entities.ObjectValues;

import java.util.regex.Pattern;

public class Email extends ObjectValues<String> {
    private  final Pattern EmailRegexPattern = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public Email(String value) {
        super(value);
        this.validate(value);
    }


    public void validate(String email){
        if (email == null || email.isBlank() || ! this.EmailRegexPattern.matcher(email).matches()) {
            throw new RuntimeException("Email inválido");
        }

    }
}
