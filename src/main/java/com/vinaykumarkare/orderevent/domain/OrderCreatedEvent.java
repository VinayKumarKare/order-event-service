package com.vinaykumarkare.orderevent.domain;
import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
public record OrderCreatedEvent(String eventId, UUID orderId, String customerId, String itemCode,
                                int quantity, BigDecimal amount, Instant occurredAt) {}
