package com.petshop.domain.product.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Builder
public class ProductStatsDto {
    
    private final long totalCount;
    private final long activeCount;
    private final long outOfStockCount;
    private final BigDecimal totalValue;
    private final Map<String, Long> categoryStats;
    private final Map<String, Long> petTypeStats;
    
    public double getActiveRatio() {
        if (totalCount == 0) return 0.0;
        return (double) activeCount / totalCount * 100;
    }
    
    public double getOutOfStockRatio() {
        if (totalCount == 0) return 0.0;
        return (double) outOfStockCount / totalCount * 100;
    }
    
    public BigDecimal getAverageValue() {
        if (totalCount == 0) return BigDecimal.ZERO;
        return totalValue.divide(BigDecimal.valueOf(totalCount), 2, java.math.RoundingMode.HALF_UP);
    }
}