
package kommasz.com.server.modules.users.infra.presenters;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import kommasz.com.server.modules.users.application.dto.in.CreateUserDto;
import kommasz.com.server.modules.users.application.dto.in.UpdateUserProfileDto;
import kommasz.com.server.modules.users.application.dto.out.CreateUserUseCaseReturnType;
import kommasz.com.server.modules.users.application.usecases.CreateUserUseCase;
import kommasz.com.server.modules.users.application.usecases.GetUserUseCase;
import kommasz.com.server.modules.users.application.usecases.ToggleUserStatusUseCase;
import kommasz.com.server.modules.users.application.usecases.UpdateUserProfileUseCase;
import kommasz.com.server.modules.users.domain.entities.PublicUser;
import kommasz.com.server.shared.Entities.PaginatedInput;
import kommasz.com.server.shared.Entities.PaginatedResponse;
import kommasz.com.server.shared.ObjectValues.Id;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Tag(
        name = "Users",
        description = "Endpoints for user management and account operations."
)
public class UserController {

    private  final GetUserUseCase getUserUseCase;
    private  final CreateUserUseCase createUserUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ToggleUserStatusUseCase toggleUserStatusUseCase;

    public UserController(GetUserUseCase getUserUseCase, CreateUserUseCase createUserUseCase, UpdateUserProfileUseCase updateUserProfileUseCase, ToggleUserStatusUseCase toggleUserStatusUseCase) {
        this.getUserUseCase = getUserUseCase;
        this.createUserUseCase = createUserUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.toggleUserStatusUseCase = toggleUserStatusUseCase;
    }


    @GetMapping
    @Operation(
            summary = "List users",
            description = "Retrieves a paginated list of registered users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<PaginatedResponse<PublicUser>> getAll(

            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") int limit
    ) {

        return  ResponseEntity.ok(this.getUserUseCase.getAll(new PaginatedInput(limit , page)));
    }



    @GetMapping("/{id}")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a user's public information using their unique identifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<PublicUser> getById(
            @Parameter(description = "Unique user identifier", required = true)
            @PathVariable String id
    ) {

        return ResponseEntity.ok(this.getUserUseCase.getByUserId(new Id(id)));
    }

    @PostMapping
    @Operation(
            summary = "Create user",
            description = "Registers a new user account."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Email already in use")
    })
    public ResponseEntity<CreateUserUseCaseReturnType> create(
            @RequestBody CreateUserDto dto
            ) {

        return  ResponseEntity.ok(this.createUserUseCase.execute(dto));
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Toggle User status"
    )
    public ResponseEntity<CreateUserUseCaseReturnType>  toggleStatus(
            @Parameter(description = "Unique user identifier", required = true)
            @PathVariable String id
    ) {

        return  ResponseEntity.ok(this.toggleUserStatusUseCase.execute(new Id(id)));
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Update User Profile"
    )
    public ResponseEntity<CreateUserUseCaseReturnType>  updateProfile(
            @Parameter(description = "Unique user identifier", required = true)
            @PathVariable String id,
            @RequestBody UpdateUserProfileDto dto
    ) {

        return  ResponseEntity.ok(this.updateUserProfileUseCase.execute(dto , new Id(id)));
    }

}
