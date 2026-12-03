package shop.orders.customeractivity;

import io.cratis.arc.artifacts.FromServices;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.queries.Path;
import io.cratis.chronicle.spring.Chronicle;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/** A different view of the same facts: one row per customer instead of one per order. */
@io.cratis.arc.artifacts.ReadModel
@io.cratis.chronicle.readModels.ReadModel
@AllowAnonymous
public record CustomerActivity(String id, int ordersPlaced, BigDecimal totalOrdered, Instant lastOrderAt) {

    /** The query: how active is this customer? */
    @Path("/api/customers/by-id")
    public static CustomerActivity byId(String id, @FromServices Chronicle chronicle) {
        return chronicle.readModel(CustomerActivity.class, id);
    }

    /** The query: every customer, biggest spenders first. */
    @Path("/api/customers")
    public static List<CustomerActivity> all(@FromServices Chronicle chronicle) {
        return chronicle.readModels(CustomerActivity.class).stream()
                .sorted(Comparator.comparing(CustomerActivity::totalOrdered).reversed())
                .toList();
    }
}
