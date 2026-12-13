package kommasz.com.server.modules.users.application.usecases;

import kommasz.com.server.modules.users.application.dto.in.UpdateUserProfileDto;
import kommasz.com.server.modules.users.application.dto.out.CreateUserUseCaseReturnType;
import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.modules.users.domain.objectValues.Name;
import kommasz.com.server.modules.users.domain.repositories.UserRepository;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;
import org.springframework.stereotype.Service;


@Service
public class UpdateUserProfileUseCase {

    private final UserRepository userRepository;

    public UpdateUserProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CreateUserUseCaseReturnType execute(UpdateUserProfileDto dto , Id id) {
        final Email email = new Email(dto.email());
        final Name name = new Name(dto.name());
        this.userRepository.getByEmail(email)
                .ifPresent(user -> {
                    if(!user.getId().isEqual(id)) {
                        throw new RuntimeException("Email already in use");
                    }
                }
        );
        User user = this.userRepository.getById(id).orElseThrow(()-> new RuntimeException("User not found with this ID"));
        user.setName(name);
        user.setEmail(email);
        this.userRepository.save(user);
        return  new CreateUserUseCaseReturnType(id , "User profile updated");
    }
}
