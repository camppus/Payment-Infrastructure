package kommasz.com.server.modules.users.application.usecases;

import kommasz.com.server.infra.Security.hasher.HasherService;
import kommasz.com.server.modules.users.application.dto.in.CreateUserDto;
import kommasz.com.server.modules.users.application.dto.out.CreateUserUseCaseReturnType;
import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.modules.users.domain.objectValues.Name;
import kommasz.com.server.modules.users.domain.objectValues.Password;
import kommasz.com.server.modules.users.domain.repositories.UserRepository;
import kommasz.com.server.shared.ObjectValues.Email;
import org.springframework.stereotype.Service;

@Service
public class CreateUserUseCase {
    private  final HasherService hasherService;
    private final UserRepository userRepository;

    public CreateUserUseCase(HasherService hasherService, UserRepository userRepository) {
        this.hasherService = hasherService;
        this.userRepository = userRepository;
    }


    public CreateUserUseCaseReturnType execute(CreateUserDto dto) {

        final Email email = new Email(dto.email());
        final Password password = new Password(dto.password());
        final Name name = new Name(dto.name());
        final String hash = this.hasherService.hash(password.getValue());
        final Password hashedPassword = Password.fromPersistence(hash);
        this.userRepository.getByEmail(email)
                .ifPresent(user -> {
                    throw new RuntimeException("Email already in use");
        });
        User user = User.create(name, email , hashedPassword);
        this.userRepository.save(user);
        return  new CreateUserUseCaseReturnType(user.getId() , "User created");
    }
}
