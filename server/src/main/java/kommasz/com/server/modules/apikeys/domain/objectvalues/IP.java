
package kommasz.com.server.modules.apikeys.domain.objectvalues;

import kommasz.com.server.shared.Entities.ObjectValues;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class IP extends ObjectValues<String> {

    public IP(String value) {
        super(value);
        validate(value);
    }

    private void validate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("IP cannot be empty");
        }

        if (!value.matches("^[0-9a-fA-F:.]+$")) {
            throw new IllegalArgumentException("Invalid IP address");
        }

        try {
            InetAddress.getByName(value);
        } catch (UnknownHostException e)
        {
            throw new IllegalArgumentException("Invalid IP address", e);
        }
    }
}

