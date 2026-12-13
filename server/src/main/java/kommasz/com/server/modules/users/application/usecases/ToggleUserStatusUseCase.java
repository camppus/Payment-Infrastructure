package kommasz.com.server.modules.users.application.usecases;

import kommasz.com.server.modules.users.application.dto.out.CreateUserUseCaseReturnType;
import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.modules.users.domain.repositories.UserRepository;
import kommasz.com.server.shared.ObjectValues.Id;
import org.springframework.stereotype.Service;

@Service
public class ToggleUserStatusUseCase {

    private final UserRepository userRepository;

    public ToggleUserStatusUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CreateUserUseCaseReturnType execute(Id id) {
        User user = this.userRepository.getById(id).orElseThrow(()-> new RuntimeException("User not found with this ID"));
        user.toggleIsActive();
        this.userRepository.save(user);
        return  new CreateUserUseCaseReturnType(id , "User status updated");
    }
}
