package com.example.rateprovider.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.Objects;
import java.util.Random;


public final class RandomRateGenerationPolicy implements RateGenerationPolicy {

    private static final int SCALE = 4;
    private final BigDecimal base;
    private final BigDecimal amplitude;
    private final Random random;

    public RandomRateGenerationPolicy(BigDecimal base, BigDecimal amplitude) {
        this(base, amplitude, new SecureRandom());
    }

    public RandomRateGenerationPolicy(BigDecimal base, BigDecimal amplitude, Random random) {
        this.base = Objects.requireNonNull(base, "base");
        this.amplitude = Objects.requireNonNull(amplitude, "amplitude");
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public BigDecimal generate() {
        BigDecimal delta = amplitude.multiply(randomDirection()).setScale(SCALE, RoundingMode.HALF_UP);
        return base.add(delta).max(BigDecimal.ZERO);
    }

    private BigDecimal randomDirection() {
        double factor = random.nextDouble() * 2 - 1; // value in [-1; 1]
        return BigDecimal.valueOf(factor);
    }
}
