package shop.orders.placeorder;

import io.cratis.arc.commands.CommandContext;
import io.cratis.arc.java.BlockingCommandValidator;
import io.cratis.arc.results.ValidationResult;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** The validation that runs before the handler does. */
public final class PlaceOrderValidator implements BlockingCommandValidator<PlaceOrder> {
    @Override
    public Class<PlaceOrder> getCommandType() {
        return PlaceOrder.class;
    }

    @Override
    public List<ValidationResult> validate(PlaceOrder command, CommandContext context) {
        var results = new ArrayList<ValidationResult>();
        if (command.lines() == null || command.lines().isEmpty()) {
            results.add(ValidationResult.error("An order needs at least one item.", List.of("lines")));
            return results;
        }
        if (command.lines().stream().anyMatch(line -> line.quantity().value() < 1)) {
            results.add(ValidationResult.error("Quantity must be at least one.", List.of("lines")));
        }
        if (command.lines().stream().anyMatch(line -> line.unitPrice().value().compareTo(BigDecimal.ZERO) <= 0)) {
            results.add(ValidationResult.error("Unit price must be greater than zero.", List.of("lines")));
        }
        return results;
    }
}
