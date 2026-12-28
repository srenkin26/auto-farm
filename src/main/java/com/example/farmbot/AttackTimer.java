package com.example.farmbot;

import java.util.Random;

/** Случайная пауза 1000–2300 мс. Не зависит от Minecraft. */
public final class AttackTimer {
    public static final long MIN_DELAY_MS = 1000;
    public static final long MAX_DELAY_MS = 2300;
    private static final long TICK_MS = 50;

    private final Random random = new Random();
    private long startNanos;
    private long delayMs;

    public void restart(long nowNanos) {
        startNanos = nowNanos;
        delayMs = random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1);
    }

    public boolean isReady(long nowNanos) {
        long elapsed = (nowNanos - startNanos) / 1_000_000;
        if (elapsed < MIN_DELAY_MS) {
            return false;
        }
        // Если следующий тик уже выйдет за 2300 мс, атакуем сейчас
        return elapsed >= delayMs || elapsed + TICK_MS > MAX_DELAY_MS;
    }
}
