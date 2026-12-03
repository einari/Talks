package shop.orders.placeorder

import io.cratis.arc.commands.CommandContext
import io.cratis.arc.commands.CommandValidator
import io.cratis.arc.results.ValidationResult
import java.math.BigDecimal
import org.springframework.stereotype.Component

/** The validation that runs before the handler does. */
@Component
class PlaceOrderValidator : CommandValidator<PlaceOrder> {
    override val commandType: Class<PlaceOrder> = PlaceOrder::class.java

    override suspend fun validate(command: PlaceOrder, context: CommandContext): List<ValidationResult> = buildList {
        if (command.lines.isEmpty()) add(ValidationResult.error("An order needs at least one item.", listOf("lines")))
        if (command.lines.any { it.quantity.units < 1 }) add(ValidationResult.error("Quantity must be at least one.", listOf("lines")))
        if (command.lines.any { it.unitPrice.amount <= BigDecimal.ZERO }) add(ValidationResult.error("Unit price must be greater than zero.", listOf("lines")))
    }
}
