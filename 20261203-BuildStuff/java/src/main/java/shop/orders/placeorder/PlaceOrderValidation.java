package shop.orders.placeorder;

import io.cratis.arc.commands.CommandValidator;
import io.cratis.arc.java.BlockingCommandValidatorAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Arc only runs {@code CommandValidator} beans, so the blocking Java validator is registered through its adapter. */
@Configuration
public class PlaceOrderValidation {
    @Bean
    public CommandValidator<PlaceOrder> placeOrderValidator() {
        return new BlockingCommandValidatorAdapter<>(new PlaceOrderValidator());
    }
}
