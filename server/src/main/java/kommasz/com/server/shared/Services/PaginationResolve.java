
package kommasz.com.server.shared.Services;

import kommasz.com.server.shared.Entities.PaginatedInput;
import org.springframework.stereotype.Component;

public class PaginationResolve {
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 100;

    private PaginationResolve() {}

    public static PaginatedInput resolve(PaginatedInput input) {

        if (input == null) {
            return new PaginatedInput(DEFAULT_PAGE, DEFAULT_LIMIT);
        }

        int page = Math.max(input.page(), DEFAULT_PAGE);

        int limit = input.limit() <= 0
                ? DEFAULT_LIMIT
                : Math.min(input.limit(), MAX_LIMIT);

        return new PaginatedInput(page, limit);
    }
}
