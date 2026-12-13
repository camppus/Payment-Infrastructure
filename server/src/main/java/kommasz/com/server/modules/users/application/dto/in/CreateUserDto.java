package kommasz.com.server.modules.users.application.dto.in;

import jakarta.validation.constraints.Email;

public record CreateUserDto(
        @Email
        String email,
        String name,
        String password
) {
}
