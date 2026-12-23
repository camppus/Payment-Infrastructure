package kommasz.com.server.modules.apikeys.domain.repositories;

import kommasz.com.server.modules.apikeys.domain.entities.ApiKey;
import kommasz.com.server.shared.Entities.PaginatedInput;
import kommasz.com.server.shared.Entities.PaginatedResponse;
import kommasz.com.server.shared.ObjectValues.Id;
import java.util.Optional;

public interface ApikeyRepositiry {
    void save(ApiKey apiKey);
    void delete(Id id);
    Optional<ApiKey> getById(Id id);
    PaginatedResponse<ApiKey> getAll(PaginatedInput input) ;
    PaginatedResponse<ApiKey> getAllByOwnerId(PaginatedInput input , Id ownerId) ;

}
