package com.practice;

import java.math.BigDecimal;
import java.util.List;

public sealed interface Operator permits BinaryOperator, UnaryOperator {

    String symbol();

    BigDecimal apply(List<BigDecimal> operands);
}
