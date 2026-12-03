defmodule Shop.Orders.OrderDetails.ForOrderReadModel.WhenProjecting.AnOrderLifecycle do
  @moduledoc """
  Scenarios A to F on the read side, projected by the real Chronicle kernel.
  Each stage of an order's life, then a rebuild from the full history.
  """

  use Shop.KernelCase, read_models: [Shop.Orders.OrderDetails.OrderReadModel]

  alias Cratis.Chronicle.EventSequences.EventLog
  alias Cratis.Chronicle.Testing.Integration
  alias Shop.Orders.OrderDetails.OrderReadModel
  alias Shop.Sample

  # The projection has caught up with the facts once the order reaches the status the last fact sets.
  defp order_after(client, events, status) do
    client
    |> given(Sample.order_id(), events)
    |> read_when(OrderReadModel, Sample.order_id(), &(&1.status == status))
  end

  test "Scenario A: an order that has been placed has the status Placed", %{chronicle: client} do
    order = order_after(client, [Sample.placed()], "Placed")

    assert {order.status, order.financial_status} == {"Placed", "Unpaid"}
    assert {order.subtotal, order.total} == {Sample.subtotal(), Sample.subtotal()}
    assert order.customer_id.value == Sample.customer_id()
    assert length(order.lines) == 2
  end

  test "Scenario B: a discount is reflected and the total is reduced by it", %{chronicle: client} do
    client |> given(Sample.order_id(), [Sample.placed(), Sample.discounted()])
    order = read_when(client, OrderReadModel, Sample.order_id(), &(&1.discount == Sample.discount()))

    assert {order.subtotal, order.discount, order.total} == {Sample.subtotal(), Sample.discount(), Sample.amount_due()}
  end

  test "Scenario C: a payment is reflected and the order becomes Paid", %{chronicle: client} do
    order = order_after(client, [Sample.placed(), Sample.discounted(), Sample.paid()], "Paid")

    assert order.amount_paid == Sample.amount_due()
    assert {order.status, order.financial_status} == {"Paid", "Paid"}
  end

  test "Scenario D: a shipment is reflected", %{chronicle: client} do
    order = order_after(client, [Sample.placed(), Sample.discounted(), Sample.paid(), Sample.shipped()], "Shipped")

    assert {order.status, order.tracking_number} == {"Shipped", Sample.tracking_number()}
  end

  test "Scenario E: a refund is reflected and the financial status is Refunded", %{chronicle: client} do
    order = order_after(client, [Sample.placed(), Sample.discounted(), Sample.paid(), Sample.refunded()], "Refunded")

    assert order.amount_refunded == Sample.amount_due()
    assert {order.status, order.financial_status} == {"Refunded", "Refunded"}
  end

  test "Scenario F: rebuilding from the full history matches the expected state", %{chronicle: client} do
    history = [Sample.placed(), Sample.discounted(), Sample.paid(), Sample.shipped(), Sample.refunded()]
    existing = order_after(client, history, "Refunded")
    facts_before = stored_facts(client)

    # A rebuild folds the stored facts again, into a read model nothing was ever written to:
    # replay what the first store holds into a second, empty one and let its projection build the order from scratch.
    {:ok, rebuild_client} =
      Integration.setup_isolated_client([event_types: Sample.event_types(), read_models: [OrderReadModel]], :rebuild)

    rebuild_client |> given(Sample.order_id(), facts_before)
    rebuilt = read_when(rebuild_client, OrderReadModel, Sample.order_id(), &(&1.status == "Refunded"))

    assert {rebuilt.status, rebuilt.financial_status} == {"Refunded", "Refunded"}

    assert {rebuilt.subtotal, rebuilt.discount, rebuilt.total} ==
             {Sample.subtotal(), Sample.discount(), Sample.amount_due()}

    assert {rebuilt.amount_paid, rebuilt.amount_refunded} == {Sample.amount_due(), Sample.amount_due()}
    assert rebuilt.tracking_number == Sample.tracking_number()
    assert Map.drop(rebuilt, [:placed_at, :shipped_at]) == Map.drop(existing, [:placed_at, :shipped_at])

    # No historical event was modified, and none was added.
    assert stored_facts(client) == facts_before
    assert length(facts_before) == 5
  end

  defp stored_facts(client) do
    {:ok, events} = EventLog.get_for_event_source(Sample.order_id(), client: client, decode: true)
    Enum.map(events, & &1.event)
  end
end
