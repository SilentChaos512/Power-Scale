package net.silentchaos512.powerscale.core;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.silentchaos512.powerscale.Config;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Computes advancement-based values for difficulty expressions. Only advancements with a display
 * (those visible on the advancement screen) are counted, which excludes recipe unlocks. Each
 * advancement is weighted by its frame type (task, goal, challenge), with weights set in the config.
 * <p>
 * Results are cached per player. A player's entry is cleared when they gain or lose advancement
 * progress, and all entries go stale when the advancement set is reloaded (a new
 * {@link ServerAdvancementManager}) or the weights change.
 */
public final class AdvancementDifficulty {
    // Keyed on PlayerAdvancements, which outlives respawns and dimension changes and is dropped on logout
    private static final Map<PlayerAdvancements, Cached> PLAYER_CACHE = new WeakHashMap<>();
    private static Cached totalCache = null;

    private AdvancementDifficulty() {}

    /**
     * The weighted sum of advancements the player has completed. Zero for non-server players.
     */
    public static double getWeightedCount(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return 0.0;

        var manager = serverPlayer.level().getServer().getAdvancements();
        var weights = Weights.fromConfig();
        var playerAdvancements = serverPlayer.getAdvancements();

        var cached = PLAYER_CACHE.get(playerAdvancements);
        if (cached != null && cached.isValid(manager, weights)) {
            return cached.value;
        }

        double total = 0.0;
        for (AdvancementHolder holder : manager.getAllAdvancements()) {
            double weight = weights.of(holder);
            if (weight != 0.0 && playerAdvancements.getOrStartProgress(holder).isDone()) {
                total += weight;
            }
        }

        PLAYER_CACHE.put(playerAdvancements, new Cached(manager, weights, total));
        return total;
    }

    /**
     * The weighted sum of all advancements that can be earned on this server.
     */
    public static double getWeightedTotal(ServerAdvancementManager manager) {
        var weights = Weights.fromConfig();
        if (totalCache != null && totalCache.isValid(manager, weights)) {
            return totalCache.value;
        }

        double total = 0.0;
        for (AdvancementHolder holder : manager.getAllAdvancements()) {
            total += weights.of(holder);
        }

        totalCache = new Cached(manager, weights, total);
        return total;
    }

    /**
     * The weighted fraction of advancements the player has completed, from 0 to 1. Zero for non-server players.
     */
    public static double getWeightedRatio(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return 0.0;

        var total = getWeightedTotal(serverPlayer.level().getServer().getAdvancements());
        if (total <= 0.0) return 0.0;
        return getWeightedCount(serverPlayer) / total;
    }

    private record Weights(double task, double goal, double challenge) {
        static Weights fromConfig() {
            return new Weights(
                    Config.COMMON.advancementWeightTask.get(),
                    Config.COMMON.advancementWeightGoal.get(),
                    Config.COMMON.advancementWeightChallenge.get()
            );
        }

        double of(AdvancementHolder holder) {
            return holder.value().display()
                    .map(display -> of(display.getType()))
                    .orElse(0.0);
        }

        double of(AdvancementType type) {
            return switch (type) {
                case TASK -> task;
                case GOAL -> goal;
                case CHALLENGE -> challenge;
            };
        }
    }

    private record Cached(ServerAdvancementManager manager, Weights weights, double value) {
        boolean isValid(ServerAdvancementManager currentManager, Weights currentWeights) {
            return manager == currentManager && weights.equals(currentWeights);
        }
    }

    @EventBusSubscriber
    public static final class Events {
        @SubscribeEvent
        public static void onAdvancementProgress(AdvancementEvent.AdvancementProgressEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PLAYER_CACHE.remove(player.getAdvancements());
            }
        }
    }
}
