package kommasz.com.server.modules.users.application.dto.out;

import kommasz.com.server.shared.ObjectValues.Id;

public record CreateUserUseCaseReturnType(
        Id id,
        String message
) {
}
