
package kommasz.com.server.modules.apikeys.domain.entities;

import kommasz.com.server.modules.apikeys.domain.objectvalues.IP;
import kommasz.com.server.shared.Entities.Entity;
import kommasz.com.server.shared.ObjectValues.Id;
import lombok.Getter;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Getter
public class ApiKey extends Entity {
    private final Id ownerId;
    private final ApiKeyEnvironment environment;
    private ApikeyStatus status;
    private final String prefix;
    private final String keyHash;
    private String title;
    private String description;
    private Instant lastUsedAt;
    private Instant expiresAt;
    private Instant revokedAt;
    private Set<IP> allowedIps;
    private final Set<ApiKeyScope> scopes;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    public ApiKey(
            Id id,
            Id ownerId,
            ApiKeyEnvironment environment,
            ApikeyStatus status,
            String keyHash,
            String title,
            String description,
            Instant expiresAt,
            Instant createdAt,
            Set<IP> allowedIps,
            Set<ApiKeyScope> scopes
    ) {
        super(id, createdAt, Optional.empty());
        this.ownerId = Objects.requireNonNull(ownerId);
        this.environment = Objects.requireNonNull(environment);
        this.status = Objects.requireNonNull(status);
        this.prefix = ApiKey.genartePrefix(environment);
        this.keyHash = requireText(keyHash, "Key hash");
        this.title = requireText(title, "Title");
        this.description = description;
        this.expiresAt = expiresAt;
        this.allowedIps = immutableCopy(allowedIps);
        this.scopes = immutableCopy(scopes);

        if (expiresAt != null && !expiresAt.isAfter(createdAt)) {
            throw new IllegalArgumentException(
                    "Expiration must be after creation"
            );
        }
    }

    public void changeTitle(String title) {
        this.title = requireText(title, "Title");
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void updateDetails(
            String title,
            String description
    ) {
        changeTitle(title);
        changeDescription(description);
    }

    public void addAllowedIp(IP ip) {
        Objects.requireNonNull(ip);

        Set<IP> updated = new HashSet<>(allowedIps);
        updated.add(ip);

        this.allowedIps = immutableCopy(updated);
    }

    public void removeAllowedIp(IP ip) {
        Objects.requireNonNull(ip);

        Set<IP> updated = new HashSet<>(allowedIps);
        updated.remove(ip);

        this.allowedIps = immutableCopy(updated);
    }

    public void replaceAllowedIps(Set<IP> ips) {
        this.allowedIps = immutableCopy(ips);
    }

    public boolean isIpAllowed(IP ip) {
        Objects.requireNonNull(ip);
        return allowedIps.isEmpty() || allowedIps.contains(ip);
    }


    public boolean hasScope(ApiKeyScope scope) {
        return scopes.contains(Objects.requireNonNull(scope));
    }

    public boolean hasAllScopes(Set<ApiKeyScope> requiredScopes) {
        return scopes.containsAll(
                Objects.requireNonNull(requiredScopes)
        );
    }

    public boolean hasAnyScope(Set<ApiKeyScope> requiredScopes) {
        return requiredScopes.stream().anyMatch(scopes::contains);
    }

    public void extendExpiration(Instant expiresAt, Instant now) {
        ensureActive(now);

        Objects.requireNonNull(expiresAt);
        Objects.requireNonNull(now);

        if (!expiresAt.isAfter(now)) {
            throw new IllegalArgumentException(
                    "Expiration must be in the future"
            );
        }

        if (this.expiresAt != null &&
                !expiresAt.isAfter(this.expiresAt)) {
            throw new IllegalArgumentException(
                    "New expiration must be later than current expiration"
            );
        }

        this.expiresAt = expiresAt;
    }

    public void removeExpiration(Instant now) {
        ensureActive(now);
        this.expiresAt = null;
    }

    public boolean isExpired(Instant now) {
        Objects.requireNonNull(now);

        return expiresAt != null && !now.isBefore(expiresAt);
    }


    public void recordUsage(Instant usedAt) {
        ensureActive(usedAt);

        if (lastUsedAt != null && usedAt.isBefore(lastUsedAt)) {
            throw new IllegalArgumentException(
                    "Usage timestamp cannot go backwards"
            );
        }

        this.lastUsedAt = usedAt;
    }


    public boolean canAuthenticate(Instant now) {
        Objects.requireNonNull(now);

        return status == ApikeyStatus.ACTIVE
                && !isExpired(now);
    }

    public void revoke(Instant revokedAt) {
        Objects.requireNonNull(revokedAt);

        ensureActive(revokedAt);

        this.status = ApikeyStatus.REVOKED;
        this.revokedAt = revokedAt;
    }


    private void ensureActive(Instant now) {
        Objects.requireNonNull(now);

        if (status != ApikeyStatus.ACTIVE) {
            throw new IllegalStateException(
                    "API key is not active"
            );
        }

        if (isExpired(now)) {
            throw new IllegalStateException(
                    "API key has expired"
            );
        }
    }

    private static String requireText(
            String value,
            String field
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty"
            );
        }

        return value.trim();
    }

    private static <T> Set<T> immutableCopy(Set<T> values) {
        Objects.requireNonNull(values);

        return Collections.unmodifiableSet(
                new HashSet<>(values)
        );
    }

    public  static  String generateSecret(ApiKeyEnvironment environment) {
        String prefix = ApiKey.genartePrefix(environment);
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return prefix + HexFormat.of().formatHex(randomBytes);
    }

    public  static  String genartePrefix(ApiKeyEnvironment environment) {
       return  environment == ApiKeyEnvironment.PRODUCTION ? "sk_alive_" : "sk_test_";
    }
}
