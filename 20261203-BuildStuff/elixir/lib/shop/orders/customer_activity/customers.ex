defmodule Shop.Orders.CustomerActivity.Customers do
  @moduledoc "The query over customers: `GET /api/orders/customer-activity/all-customers`, biggest spenders first."

  use Cratis.Arc.ReadModel, model: Shop.Orders.CustomerActivity.CustomerActivity

  alias Shop.Orders.CustomerActivity.CustomerActivity

  query :all_customers do
    case Cratis.Chronicle.all(CustomerActivity, ctx.chronicle) do
      {:ok, customers} -> {:ok, Enum.sort_by(customers, & &1.total_ordered.value, :desc)}
      other -> other
    end
  end
end
