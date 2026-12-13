package kommasz.com.server.shared.Entities;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class PaginatedResponse<T> {
    private  final List<T> data;
    private  final long page;
    private  final  int limit;
    private final  long lastPage;
    private  final  long total;
}
