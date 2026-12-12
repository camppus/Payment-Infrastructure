package kommasz.com.server.infra.EventEmmiter;

public record EventEmmiterPayload<T>(
        String topic,
        T payload
) {
}
