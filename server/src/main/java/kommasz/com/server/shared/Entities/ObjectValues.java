package kommasz.com.server.shared.Entities;

public class ObjectValues<T> {

    private final  T value;

    public ObjectValues(T value) {
        this.value = value;
    }

    protected  T getValue() {
        return  this.value;
    }
}
