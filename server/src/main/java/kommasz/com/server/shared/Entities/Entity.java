package kommasz.com.server.shared.Entities;

import kommasz.com.server.shared.ObjectValues.Id;
import lombok.Getter;

import java.time.Instant;
import java.util.Optional;


@Getter
public class Entity {
    private final Id id;
    private final Instant createdAt ;
    private Optional<Instant> updated;

    public Entity(Id id, Instant createdAt, Optional<Instant> updated) {
        this.id = id;
        this.createdAt = createdAt;
        this.updated = updated;
    }


    protected  void touch()  {
        this.updated = Optional.ofNullable(Instant.now());
    }
}
