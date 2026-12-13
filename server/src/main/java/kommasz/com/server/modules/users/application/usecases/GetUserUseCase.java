package kommasz.com.server.modules.users.application.usecases;

import kommasz.com.server.modules.users.domain.entities.PublicUser;
import kommasz.com.server.modules.users.domain.entities.User;
import kommasz.com.server.modules.users.domain.mappers.UserMapper;
import kommasz.com.server.modules.users.domain.repositories.UserRepository;
import kommasz.com.server.shared.Entities.PaginatedInput;
import kommasz.com.server.shared.Entities.PaginatedResponse;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;
import kommasz.com.server.shared.Services.PaginationResolve;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class GetUserUseCase {

    private  final UserRepository userRepository;
    private  final UserMapper userMapper;

    public GetUserUseCase(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public PublicUser getByUserId(Id id) {
        User user = this.userRepository.getById(id).orElseThrow(()-> new RuntimeException("User not found with this ID"));
        return  this.userMapper.toPublic(user);
    }

    public PublicUser getByEmail(Email email) {
        User user = this.userRepository.getByEmail(email).orElseThrow(()-> new RuntimeException("User not found with this Email"));
        return  this.userMapper.toPublic(user);
    }

    public PaginatedResponse<PublicUser> getAll(PaginatedInput input) {
        PaginatedInput pagination = PaginationResolve.resolve(input);
        PaginatedResponse<User> data = this.userRepository.getAll(pagination);
        List<PublicUser> users = data.getData().stream().map(this.userMapper::toPublic).toList();

        return new PaginatedResponse<PublicUser>(
                users,
                data.getPage(),
                data.getLimit(),
                data.getLastPage(),
                data.getTotal()
        );
    }

}
