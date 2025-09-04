package com.practice;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RpnExpressionEvaluatorTest {

    @Test
    public void shouldAddTwoValues() {
        var input = "3 4 +";

        var result = new RpnExpressionEvaluator(List.of()).evaluate(input);

        assertThat(result).isEqualByComparingTo("7");
    }

    @Test
    public void shouldSubtractTwoValues() {
        var input = "3 4 -";

        var result = new RpnExpressionEvaluator(List.of()).evaluate(input);

        assertThat(result).isEqualByComparingTo("-1");
    }

    @Test
    public void shouldMultiplyTwoValues() {
        var input = "3 4 *";

        var result = new RpnExpressionEvaluator(List.of()).evaluate(input);

        assertThat(result).isEqualByComparingTo("12");
    }

    @Test
    public void shouldDivideTwoValues() {
        var input = "7 3 /";

        var result = new RpnExpressionEvaluator(List.of()).evaluate(input);

        assertThat(result).isEqualByComparingTo("2.33");
    }

    @Test
    public void shouldThrowWhenDivideByZero() {
        var input = "7 0 /";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(DivideByZeroException.class)
            .hasMessage("Division by zero encountered");
    }

    @Test
    public void shouldThrowWhenEmptyExpression() {
        var input = "   ";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("RPN expression is invalid");
    }

    @Test
    public void shouldThrowWhenOperandsAreMissing() {
        var input = "3 + ";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("One or more operands are absent");
    }

    @Test
    public void shouldThrowWhenRpnExpressionIsInvalid() {
        var input = " 3 + ";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(InvalidRpnExpressionException.class)
            .hasMessage("RPN expression is invalid");
    }

    @Test
    public void shouldThrowWhenRpnExpressionHasInvalidOperator() {
        var input = "3 4 @ ";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(InvalidRpnExpressionException.class)
            .hasMessage("RPN expression is invalid");
    }

    @Test
    public void shouldThrowWhenRpnExpressionHasInvalidStructure() {
        var input = "5 4 + 1";

        assertThatThrownBy(() -> new RpnExpressionEvaluator(List.of()).evaluate(input))
            .isInstanceOf(InvalidRpnExpressionException.class)
            .hasMessage("RPN expression is invalid");
    }

    @Test
    public void shouldEvaluateExpr() {
        var input1 = "1 3 5 9 3 + - / *"; // => -0.43 (-0.42857142857142855)
        var input2 = "-2 4 * -4 /"; // => 2.00
        var input3 = "3 4 * 5.2 -6.01 * +"; // => -19.25

        var result1 = new RpnExpressionEvaluator(List.of()).evaluate(input1);
        var result2 = new RpnExpressionEvaluator(List.of()).evaluate(input2);
        var result3 = new RpnExpressionEvaluator(List.of()).evaluate(input3);

        assertThat(result1).isEqualByComparingTo("-0.43");
        assertThat(result2).isEqualByComparingTo("2.00");
        assertThat(result3).isEqualByComparingTo("-19.25");
    }

    @Test
    public void shouldModTwoValues() {
        var input = "11 2 %";

        var evaluator = new RpnExpressionEvaluator(
            List.of(
                new BinaryOperator("%", (left, right) -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) throw new DivideByZeroException("Division by zero encountered");
                    return left.remainder(right);
                })
            )
        );
        var result = evaluator.evaluate(input);

        assertThat(result).isEqualByComparingTo("1");
    }

    @Test
    public void shouldHandleSqrt() {
        var input = "9 sqrt";
        var input2 = "10 9 sqrt /";

        var evaluator = new RpnExpressionEvaluator(List.of(new UnaryOperator("sqrt", bd -> bd.sqrt(MathContext.UNLIMITED))));
        var result = evaluator.evaluate(input);
        var result2 = evaluator.evaluate(input2);

        assertThat(result).isEqualByComparingTo("3");
        assertThat(result2).isEqualByComparingTo("3.33");
    }

}
