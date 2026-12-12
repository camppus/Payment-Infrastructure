package kommasz.com.server.modules.users.domain.repositories;

import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.shared.Entities.PaginatedInput;
import kommasz.com.server.shared.Entities.PaginatedResponse;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    void delete(Id id) ;
    Optional<User> getById(Id id) ;
    Optional<User> getByEmail(Email email) ;
    PaginatedResponse<User> getAll(PaginatedInput input) ;
}
