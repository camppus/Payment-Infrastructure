package kommasz.com.server.shared.Entities;

public record  PaginatedInput(
        int limit,
        long page
) {
}
