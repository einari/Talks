defmodule Shop.Orders.OrderDetails.Orders do
  @moduledoc "The queries over orders: `GET /api/orders/order-details/order-by-id?id=…` and `…/all-orders`."

  use Cratis.Arc.ReadModel, model: Shop.Orders.OrderDetails.OrderReadModel

  alias Shop.Orders.OrderDetails.OrderReadModel

  query :order_by_id, params: [id: :uuid], many: false do
    Cratis.Chronicle.read_model(OrderReadModel, id, ctx.chronicle)
  end

  query :all_orders do
    Cratis.Chronicle.all(OrderReadModel, ctx.chronicle)
  end
end
