package shop.orders

import io.cratis.arc.results.ValidationResult
import io.cratis.arc.validation.ValidationFailure

/** A business rule said no. Arc turns it into validation feedback, so nothing is recorded and the caller learns why. */
class OrderRefused(message: String, member: String = "orderId") : RuntimeException(message), ValidationFailure {
    override val validationResults: List<ValidationResult> = listOf(ValidationResult.error(message, listOf(member)))
}
