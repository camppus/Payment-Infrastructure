package kommasz.com.server.modules.users.domain.objectValues;

import kommasz.com.server.shared.Entities.ObjectValues;

public class Name extends ObjectValues<String> {

    public Name(String value) {
        super(value);
        this.validate(value);
    }

    private void validate(String name) throws IllegalArgumentException {
        String[] names = name.split(" ");
        String fisrtName= names[0];
        String lastName = names[1];

        if(fisrtName.isBlank() || fisrtName.isEmpty() || fisrtName.length() <3) {
            throw  new IllegalArgumentException("FirstName Error");
        }

        if(lastName.isBlank() || lastName.isEmpty() || lastName.length() <3) {
            throw  new IllegalArgumentException("lastName Error");
        }

    }

}
