package com.practice;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

public final class UnaryOperator implements Operator {

    private final String symbol;
    private final Function<BigDecimal, BigDecimal> operation;

    public UnaryOperator(String symbol, Function<BigDecimal, BigDecimal> operation) {
        this.symbol = symbol;
        this.operation = operation;
    }

    @Override
    public String symbol() {
        return symbol;
    }

    @Override
    public BigDecimal apply(List<BigDecimal> operands) {
        var operand = operands.getFirst();
        return operation.apply(operand);
    }
}
