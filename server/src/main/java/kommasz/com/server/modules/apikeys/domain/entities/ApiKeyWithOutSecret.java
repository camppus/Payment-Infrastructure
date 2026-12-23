package kommasz.com.server.modules.apikeys.domain.entities;

import kommasz.com.server.modules.apikeys.domain.objectvalues.IP;
import kommasz.com.server.shared.ObjectValues.Id;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

public record ApiKeyWithOutSecret (
        Id id,
        Id ownerId,
       Instant createdAt,
       Optional<Instant> updated,
       ApiKeyEnvironment environment,
       ApikeyStatus status,
       String prefix,
       String title,
       String description,
       Instant lastUsedAt,
       Instant expiresAt,
       Instant revokedAt,
       Set<IP>allowedIps,
       Set<ApiKeyScope> scopes
)  {
}
