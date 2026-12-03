defmodule Shop.Orders.NotifyShipment.ForShipmentNotice.WhenAnOrderHasBeenShipped do
  @moduledoc "When OrderShipped is recorded, the customer is told — with the tracking number."

  use Cratis.Chronicle.Testing.ReadModelScenario,
    event_types: Shop.Sample.event_types(),
    reactors: [Shop.Orders.NotifyShipment.ShipmentNotice]

  alias Shop.Sample

  defmodule RecordingNotices do
    @moduledoc false
    @behaviour Shop.Orders.NotifyShipment.ShipmentNotices

    @impl true
    def send_notice(customer, order, tracking) do
      send(Application.fetch_env!(:shop, :notice_listener), {:notice, customer, order, tracking})
      :ok
    end
  end

  test "should tell the customer", %{scenario: scenario} do
    # A reactor reads the order read model; the in-memory kernel serves none, so the spec stands one in.
    Application.put_env(:shop, :notice_listener, self())
    Application.put_env(:shop, :shipment_notices, RecordingNotices)
    Application.put_env(:shop, :customer_of, fn _order -> Sample.customer_id() end)

    on_exit(fn ->
      Enum.each([:notice_listener, :shipment_notices, :customer_of], &Application.delete_env(:shop, &1))
    end)

    given_events(scenario, Sample.order_id(), [Sample.shipped()])

    assert_receive {:notice, customer, order, tracking}, 2_000
    assert {customer, order, tracking} == {Sample.customer_id(), Sample.order_id(), Sample.tracking_number()}
  end
end
