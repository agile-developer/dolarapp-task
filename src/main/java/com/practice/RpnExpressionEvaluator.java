package com.practice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RpnExpressionEvaluator {

    private final Map<String, Operator> symbolToOperator = new ConcurrentHashMap<>();

    public RpnExpressionEvaluator(List<Operator> operators) {
        symbolToOperator.put("+", new BinaryOperator("+", BigDecimal::add));
        symbolToOperator.put("-", new BinaryOperator("-", BigDecimal::subtract));
        symbolToOperator.put("*", new BinaryOperator("*", BigDecimal::multiply));
        symbolToOperator.put("/", new BinaryOperator("/",
                (left, right) -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) throw new DivideByZeroException("Division by zero encountered");
                    return left.divide(right, 10, RoundingMode.HALF_UP);
                }
            )
        );
        operators.forEach(operator ->
            symbolToOperator.put(operator.symbol(), operator)
        );
    }

    public BigDecimal evaluate(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("RPN expression is invalid");
        }
        var terms = expression.split("\\s");
        var stack = new ArrayDeque<BigDecimal>();
        Arrays.stream(terms).forEach(current -> {
            if (symbolToOperator.containsKey(current)) {
                var operator = symbolToOperator.get(current);
                BigDecimal result;
                switch (operator) {
                    case BinaryOperator ignored -> {
                        var operands = getOperands(stack);
                        result = operator.apply(List.of(operands.left(), operands.right()));
                    }
                    case UnaryOperator ignored -> {
                        var operand = stack.pop();
                        result = operator.apply(List.of(operand));
                    }
                }
                stack.push(result);
            } else {
                BigDecimal operand;
                try {
                    operand = new BigDecimal(current);
                } catch (Exception e) {
                    throw new InvalidRpnExpressionException("RPN expression is invalid");
                }
                stack.push(operand);
            }
        });
        // There should be exactly one element in the stack at the end.
        if (stack.size() != 1) {
            throw new InvalidRpnExpressionException("RPN expression is invalid");
        }
        var result = stack.pop();
        return result.setScale(2, RoundingMode.HALF_UP);
    }

    private Operands getOperands(ArrayDeque<BigDecimal> stack) {
        var right = (stack.peek() != null) ? stack.pop() : null;
        var left = (stack.peek() != null) ? stack.pop() : null;
        if (right == null || left == null)
            throw new IllegalStateException("One or more operands are absent");
        return new Operands(left, right);
    }
}
