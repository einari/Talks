package shop.orders;

import io.cratis.arc.chronicle.EventsWithConcurrencyScopes;
import java.util.Optional;

/** Decision helpers shared by the state-changing slices. */
public final class Decision {
    private Decision() {
    }

    /** The order must exist: a decision needs history to decide on. */
    public static OrderState placed(Optional<OrderState> order) {
        return order.filter(state -> state.status() != OrderStatus.NOT_PLACED)
                .orElseThrow(() -> new OrderRefused("The order does not exist."));
    }

    /** Record the event for this order, but only if nothing else has been recorded for it since the state was read. */
    public static EventsWithConcurrencyScopes record(OrderState state, Object event) {
        return EventsWithConcurrencyScopes.builder()
                .event(state.id(), event)
                .expectedSequenceNumber(state.id(), state.lastSequenceNumber())
                .build();
    }
}
