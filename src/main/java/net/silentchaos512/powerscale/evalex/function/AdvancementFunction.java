package net.silentchaos512.powerscale.evalex.function;

import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.AbstractFunction;
import com.ezylang.evalex.parser.Token;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.powerscale.core.AdvancementDifficulty;

/**
 * Advancement-based values for expressions that have a "player" variable.
 * See {@link AdvancementDifficulty} for what is counted.
 */
public abstract class AdvancementFunction extends AbstractFunction {
    protected abstract double compute(Player player);

    @Override
    public EvaluationValue evaluate(Expression expression, Token token, EvaluationValue... evaluationValues) throws EvaluationException {
        var playerData = expression.getDataAccessor().getData("player");
        if (playerData == null || !(playerData.getValue() instanceof Player player)) {
            throw new EvaluationException(token, "Function can only be used in expressions that have a player");
        }
        return EvaluationValue.of(compute(player), ExpressionConfiguration.defaultConfiguration());
    }

    public static final class Count extends AdvancementFunction {
        @Override
        protected double compute(Player player) {
            return AdvancementDifficulty.getWeightedCount(player);
        }
    }

    public static final class Ratio extends AdvancementFunction {
        @Override
        protected double compute(Player player) {
            return AdvancementDifficulty.getWeightedRatio(player);
        }
    }
}
