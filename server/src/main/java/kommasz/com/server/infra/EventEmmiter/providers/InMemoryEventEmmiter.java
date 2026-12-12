package kommasz.com.server.infra.EventEmmiter.providers;

import kommasz.com.server.infra.EventEmmiter.EventEmmiterPayload;
import kommasz.com.server.infra.EventEmmiter.EventEmmiterService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;


@Primary
@Component
public class InMemoryEventEmmiter  implements EventEmmiterService {


    @Override
    public void publish(EventEmmiterPayload payload) {

    }
}
