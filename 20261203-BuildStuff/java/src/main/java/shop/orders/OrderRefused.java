package shop.orders;

import io.cratis.arc.results.ValidationResult;
import io.cratis.arc.validation.ValidationFailure;
import java.util.List;

/** A business rule said no. Arc turns it into validation feedback, so nothing is recorded and the caller learns why. */
public class OrderRefused extends RuntimeException implements ValidationFailure {
    private static final long serialVersionUID = 1L;

    private final transient List<ValidationResult> results;

    public OrderRefused(String message) {
        this(message, "orderId");
    }

    public OrderRefused(String message, String member) {
        super(message);
        this.results = List.of(ValidationResult.error(message, List.of(member)));
    }

    @Override
    public List<ValidationResult> getValidationResults() {
        return results;
    }
}
