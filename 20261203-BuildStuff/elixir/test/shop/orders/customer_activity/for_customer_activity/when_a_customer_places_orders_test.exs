defmodule Shop.Orders.CustomerActivity.ForCustomerActivity.WhenACustomerPlacesOrders do
  @moduledoc "The fluent projection re-keys OrderPlaced by customer: two orders by one customer become one row."

  use Shop.KernelCase, read_models: [Shop.Orders.CustomerActivity.CustomerActivity]

  alias Shop.Orders.CustomerActivity.CustomerActivity
  alias Shop.Sample

  test "should count both orders and add up what was ordered", %{chronicle: client} do
    client
    |> given(Sample.order_id(), [Sample.placed()])
    |> given("6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0102", [Sample.placed_below_threshold()])

    activity = read_when(client, CustomerActivity, Sample.customer_id(), &(&1.orders_placed == 2))

    assert activity.orders_placed == 2
    assert activity.total_ordered.value == 118.0
  end
end
