package kommasz.com.server.modules.users.domain.entities;

import kommasz.com.server.modules.users.domain.objectValues.Name;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;

import java.time.Instant;

public record PublicUser(
         Id id,
         Name name,
         Email email,
         UserRole role,
         Boolean isActive,
         Instant createdAt,
         Instant updatedAt
) {
}
