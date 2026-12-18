package com.peak.redis.constant;

public final class RedisKeyPrefix {

    private RedisKeyPrefix() {
    }

    public static final String QUEUE_WAITING = "queue:waiting";
    public static final String QUEUE_ACTIVE = "queue:active";
    public static final String QUEUE_TOKEN_PREFIX = "queue:token:";

    public static String seatLockKey(Long concertId, Long seatId) {
        return "seat:lock:" + concertId + ":" + seatId;
    }

    public static String productStockKey(Long productId) {
        return "stock:product:" + productId;
    }

    public static String paymentIdempotencyKey(String orderId) {
        return "idempotency:pay:" + orderId;
    }

    public static String processedEventKey(String eventId) {
        return "processed:event:" + eventId;
    }
}