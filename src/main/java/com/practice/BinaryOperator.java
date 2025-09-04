package com.practice;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiFunction;

public final class BinaryOperator implements Operator {

    private final String symbol;
    private final BiFunction<BigDecimal, BigDecimal, BigDecimal> operation;

    public BinaryOperator(String symbol, BiFunction<BigDecimal, BigDecimal, BigDecimal> operation) {
        this.symbol = symbol;
        this.operation = operation;
    }

    @Override
    public String symbol() {
        return symbol;
    }

    @Override
    public BigDecimal apply(List<BigDecimal> operands) {
        var left = operands.get(0);
        var right = operands.get(1);
        return operation.apply(left, right);
    }
}
