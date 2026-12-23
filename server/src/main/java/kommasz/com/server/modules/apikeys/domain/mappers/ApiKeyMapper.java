package kommasz.com.server.modules.apikeys.domain.mappers;

import kommasz.com.server.modules.apikeys.domain.entities.ApiKey;
import kommasz.com.server.modules.apikeys.domain.entities.ApiKeyWithOutSecret;

public class ApiKeyMapper {

    public ApiKeyWithOutSecret toPublicEntity(ApiKey apiKey){
        return  new ApiKeyWithOutSecret(
                apiKey.getId(),
                apiKey.getOwnerId(),
                apiKey.getCreatedAt(),
                apiKey.getUpdated(),
                apiKey.getEnvironment(),
                apiKey.getStatus(),
                apiKey.getPrefix(),
                apiKey.getTitle(),
                apiKey.getDescription(),
                apiKey.getLastUsedAt(),
                apiKey.getExpiresAt(),
                apiKey.getRevokedAt(),
                apiKey.getAllowedIps(),
                apiKey.getScopes()
        );
    }
}
