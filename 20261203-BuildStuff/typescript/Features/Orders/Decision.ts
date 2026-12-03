import { rejected, ValidationResult } from '@cratis/arc.core';
import type { OrderState } from './OrderState.js';

/** A business rule said no: nothing is recorded and the caller learns why. */
export const refuse = (message: string, member = 'orderId') => rejected(ValidationResult.error(message, { members: [member] }));

/** The order must exist: a decision needs history to decide on. */
export const exists = (order: OrderState | null): order is OrderState => !!order && order.status !== 'NotPlaced';
