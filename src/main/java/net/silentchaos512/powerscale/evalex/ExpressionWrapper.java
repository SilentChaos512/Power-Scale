package net.silentchaos512.powerscale.evalex;

import com.ezylang.evalex.Expression;
import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.silentchaos512.powerscale.config.ConfiguredExpression;

public record ExpressionWrapper(Expression expression) implements ExpressionExtension<ExpressionWrapper> {
    public static final Codec<ExpressionWrapper> CODEC = Codec.STRING
            .xmap(
                    ExpressionWrapper::of,
                    wrapper -> wrapper.expression().getExpressionString()
            );

    public static final StreamCodec<FriendlyByteBuf, ExpressionWrapper> STREAM_CODEC = StreamCodec.of(
            (buf, val) -> buf.writeUtf(val.expression.getExpressionString()),
            buf -> ExpressionWrapper.of(buf.readUtf())
    );

    /**
     * Creates a wrapped expression using the same configuration as configured expressions, so that inline expressions
     * in data packs have access to the custom functions (REDUCED_SCALING, etc.)
     *
     * @param expressionString The expression
     * @return A new expression wrapper
     */
    public static ExpressionWrapper of(String expressionString) {
        return new ExpressionWrapper(new Expression(expressionString, ConfiguredExpression.getDefaultExpressionConfiguration()));
    }

    @Override
    public String getDescription() {
        return "unnamed wrapper";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;

        if (!(obj instanceof ExpressionWrapper other)) return false;

        return this.expression.getExpressionString().equals(other.expression.getExpressionString());
    }

    @Override
    public int hashCode() {
        return this.expression.getExpressionString().hashCode();
    }
}
