package kommasz.com.server.shared.Entities;

import java.util.Objects;

public class ObjectValues<T> {

    private final  T value;

    public ObjectValues(T value) {
        this.value = value;
    }

    public   T getValue() {
        return  this.value;
    }

    public boolean isEqual(ObjectValues<?> other) {
        return other != null && Objects.equals(this.value, other.value);
    }
}
