defmodule Shop.Orders.OrderTimeline.ForOrderTimelineReducer.WhenAnOrderHasLivedItsLife do
  @moduledoc "The reducer folds the whole history into a story, in the order things happened."

  use Cratis.Chronicle.Testing.ReadModelScenario,
    event_types: Shop.Sample.event_types(),
    reducers: [Shop.Orders.OrderTimeline.OrderTimelineReducer]

  alias Shop.Orders.OrderTimeline.OrderTimelineReducer
  alias Shop.Sample

  setup_all %{scenario: scenario} do
    events = [Sample.placed(), Sample.discounted(), Sample.paid(), Sample.shipped(), Sample.refunded()]
    %{scenario: given_events(scenario, Sample.order_id(), events)}
  end

  test "should tell five chapters in order", %{scenario: scenario} do
    timeline = read_model(scenario, OrderTimelineReducer, Sample.order_id())
    assert Enum.map(timeline.entries, & &1.what) == ["Placed", "Discounted", "Paid", "Shipped", "Refunded"]
  end
end
