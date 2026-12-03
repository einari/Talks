// Package events holds the facts of the order lifecycle.
//
// Go forbids import cycles, and every slice both records facts and reads other slices' facts to decide,
// so the facts live in one package that every slice imports. Each fact is still one small file.
// The order id is not part of any payload: it is the event source id, and the time is the event's occurrence time.
package events
