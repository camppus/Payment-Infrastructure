package kommasz.com.server.modules.users.application.dto.in;

import jakarta.validation.constraints.Email;

public record UpdateUserProfileDto(
        @Email
        String email,
        String name
) {
}
