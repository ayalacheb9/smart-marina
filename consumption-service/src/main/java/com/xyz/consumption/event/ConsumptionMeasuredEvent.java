package com.xyz.consumption.event;

import java.math.BigDecimal;

public record ConsumptionMeasuredEvent(
        String eventId,
        String eventType,
        String occurredAt,
        Long pedestalId,
        String resource,
        BigDecimal quantity,
        String unit
) {}