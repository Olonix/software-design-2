package com.example.rateprovider.service;

import java.math.BigDecimal;


public interface RateGenerationPolicy {
    BigDecimal generate();
}
