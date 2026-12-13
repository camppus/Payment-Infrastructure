
package kommasz.com.server.modules.users.infra.repositories.jpa;

import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.modules.users.domain.objectValues.Name;
import kommasz.com.server.modules.users.domain.objectValues.Password;
import kommasz.com.server.modules.users.domain.repositories.UserRepository;
import kommasz.com.server.shared.Entities.PaginatedInput;
import kommasz.com.server.shared.Entities.PaginatedResponse;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JPAUserRepository implements UserRepository {

    private final SpringDataUserRepository jpaRepository;

    private UserJpaEntity toPersistence(User user) {
        UserJpaEntity entity = new UserJpaEntity();

        entity.setId(UUID.fromString(user.getId().getValue().toString()));
        entity.setName(user.getName().getValue());
        entity.setEmail(user.getEmail().getValue());
        entity.setPassword(user.getPassword().getValue());
        entity.setRole(user.getRole());
        entity.setIsActive(user.getIsActive());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setUpdatedAt(user.getUpdated().orElse(null));

        return entity;
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
               new Id(entity.getId().toString()),
                entity.getCreatedAt(),
                Optional.ofNullable(entity.getUpdatedAt()),
                new Name(entity.getName()),
                new Email(entity.getEmail()),
                Password.fromPersistence(entity.getPassword()),
                entity.getRole(),
                entity.getIsActive()
        );
    }

    @Override
    public void save(User user) {
        jpaRepository.save(toPersistence(user));
    }

    @Override
    public void delete(Id id) {
        jpaRepository.deleteById(
                UUID.fromString(id.getValue().toString())
        );
    }

    @Override
    public Optional<User> getById(Id id) {
        return jpaRepository.findById(
                UUID.fromString(id.getValue().toString())
        ).map(this::toDomain);
    }

    @Override
    public Optional<User> getByEmail(Email email) {
        return jpaRepository.findByEmail(email.getValue())
                .map(this::toDomain);
    }

    @Override
    public PaginatedResponse<User> getAll(PaginatedInput input) {

        PageRequest pageable = PageRequest.of(
                Math.toIntExact(input.page() - 1),
                Math.toIntExact(input.limit())
        );

        Page<UserJpaEntity> result =
                jpaRepository.findAll(pageable);

        return new PaginatedResponse<User>(
                result.getContent()
                        .stream()
                        .map(this::toDomain)
                        .toList(),

                result.getNumber() + 1,
                result.getSize(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }
}
