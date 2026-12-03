package shop.orders.ordertimeline;

import io.cratis.arc.artifacts.FromServices;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.queries.Path;
import io.cratis.chronicle.spring.Chronicle;
import java.util.List;

/** An order told as a story: an ordered history built by a reducer. */
@io.cratis.arc.artifacts.ReadModel
@io.cratis.chronicle.readModels.ReadModel
@AllowAnonymous
public record OrderTimeline(String id, List<TimelineEntry> entries) {

    /** The query: the story of one order. */
    @Path("/api/timelines/by-id")
    public static OrderTimeline byId(String id, @FromServices Chronicle chronicle) {
        return chronicle.readModel(OrderTimeline.class, id);
    }
}
