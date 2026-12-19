package net.silentchaos512.powerscale;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.silentchaos512.powerscale.client.PowerLevelDisplayHandler;
import net.silentchaos512.powerscale.config.ConfiguredExpression;
import net.silentchaos512.powerscale.config.ScalingAttributeConfigSet;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = PowerScale.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class Config {
    public static final Common COMMON;
    public static final Client CLIENT;
    public static final Server SERVER;

    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec SERVER_SPEC;

    static {
        var commonPair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = commonPair.getLeft();
        COMMON_SPEC = commonPair.getRight();

        var clientPair = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = clientPair.getLeft();
        CLIENT_SPEC = clientPair.getRight();

        var serverPair = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = serverPair.getLeft();
        SERVER_SPEC = serverPair.getRight();
    }

    public static final class Common {
        public final ModConfigSpec.BooleanValue detailedLogging;

        // Items
        public final ModConfigSpec.BooleanValue simpleAttributeBoosters;
        public final ModConfigSpec.BooleanValue simpleDifficultyMutators;
        public final ModConfigSpec.BooleanValue blightsDropCrystals;
        public final ModConfigSpec.BooleanValue bossesDropCrystals;
        public final ModConfigSpec.BooleanValue peacefulMobsDropCursedHearts;
        public final ModConfigSpec.DoubleValue crystalDropChance;
        public final ModConfigSpec.DoubleValue crystalDropChanceLootingBonus;
        public final ModConfigSpec.DoubleValue crystalDropCooldown;
        public final ModConfigSpec.BooleanValue difficultyMeterShowExactValue;
        // Tonics
        public final ModConfigSpec.DoubleValue healthBoosterTonicIncreaseAmount;
        public final ModConfigSpec.DoubleValue powerBoosterTonicIncreaseAmount;
        public final ModConfigSpec.DoubleValue arrowPowerBoosterTonicIncreaseAmount;
        public final ModConfigSpec.DoubleValue speedBoosterTonicIncreaseAmount;

        // Difficulty
        public final ModConfigSpec.IntValue playerTimeUntilIdle;
        public final ModConfigSpec.BooleanValue sendIdleNotification;
        public final ModConfigSpec.DoubleValue difficultyPlayerInitial;
        public final ModConfigSpec.DoubleValue difficultyPlayerMax;
        public final ModConfigSpec.DoubleValue difficultyPlayerMin;
        public final ModConfigSpec.DoubleValue difficultyPlayerExpressionMax;
        public final ModConfigSpec.DoubleValue difficultyPlayerExpressionMin;
        public final ModConfigSpec.DoubleValue difficultyBossMax;
        public final ModConfigSpec.DoubleValue difficultyBossMin;
        public final ModConfigSpec.DoubleValue difficultyHostileMax;
        public final ModConfigSpec.DoubleValue difficultyHostileMin;
        public final ModConfigSpec.DoubleValue difficultyPeacefulMax;
        public final ModConfigSpec.DoubleValue difficultyPeacefulMin;
        public final ModConfigSpec.DoubleValue difficultyLocalMax;
        public final ModConfigSpec.DoubleValue difficultyLocalMin;
        public final ModConfigSpec.DoubleValue advancementWeightTask;
        public final ModConfigSpec.DoubleValue advancementWeightGoal;
        public final ModConfigSpec.DoubleValue advancementWeightChallenge;

        public final ModConfigSpec.BooleanValue notifyOfAttributeChangesOnDeath;
        public final ModConfigSpec.BooleanValue notifyOfAttributeChangesOnSleep;
        public final ModConfigSpec.BooleanValue notifyOfAttributeChangesOnMobKill;
        public final ModConfigSpec.BooleanValue notifyOfAttributeChangesOnBossKill;

        // Blights
        public final ModConfigSpec.BooleanValue blightsStrikeWithLightning;
        public final ModConfigSpec.BooleanValue blightsMakeGiants;
        public final ModConfigSpec.BooleanValue blightsSuperchargeCreepers;

        // Expressions
        public final ConfiguredExpression playerDifficultyModifier;
        public final ConfiguredExpression difficultyMutatorPerSecond;
        public final ConfiguredExpression blightSpawnChanceHostile;
        public final ConfiguredExpression blightSpawnChancePeaceful;
        public final ConfiguredExpression blightSpawnChanceBoss;
        public final ConfiguredExpression localDifficultyOverride;
        public ModConfigSpec.BooleanValue localDifficultyUseOverride;
        public final ConfiguredExpression localDifficultyFromPlayers;
        public final ConfiguredExpression localDifficultyFromLocation;
        public final ConfiguredExpression localDifficultyLunarMultipliers;
        public final ConfiguredExpression localDifficultyGroupBonus;
        public final ConfiguredExpression playerLevelCurve;

        // Scaling Attributes
        public final ScalingAttributeConfigSet defaultScalingAttributeArrowDamage;
        public final ScalingAttributeConfigSet defaultScalingAttributeAttackDamage;
        public final ScalingAttributeConfigSet defaultScalingAttributeMaxHealth;
        public final ScalingAttributeConfigSet defaultScalingAttributeMovementSpeed;
        // Special overrides
        public final ModConfigSpec.DoubleValue playerStartingHealthOverride;

        private final Map<String, ConfiguredExpression> configuredExpressions = new HashMap<>();

        private Common(ModConfigSpec.Builder builder) {
            detailedLogging = builder
                    .comment(
                            "Prints additional (and often excessive amounts of) information to the log.",
                            "Do not use this unless you are diagnosing development issues."
                    )
                    .define("detailed_logging", false);

            simpleAttributeBoosters = builder
                    .comment("Allows the ingredients for attribute booster tonics (crystals) to be used directly")
                    .define("item.simple_attribute_boosters", false);
            simpleDifficultyMutators = builder
                    .comment("Allows the ingredients for difficulty mutator brews (cursed/enchanted hearts) to be used directly")
                    .define("item.simple_difficulty_mutators", false);
            blightsDropCrystals = builder
                    .comment("Allow blights to drop crystals.",
                            "If you want to customize drops beyond simply turning them off, you must use a data pack to override the blight drops loot table.")
                    .define("item.crystal_drops.blights_drop_crystals", true);
            bossesDropCrystals = builder
                    .comment("Allow bosses to drop crystals.",
                            "If you want to customize drops beyond simply turning them off, you must use a data pack to override the boss drops loot table.")
                    .define("item.crystal_drops.bosses_drop_crystals", true);
            peacefulMobsDropCursedHearts = builder
                    .comment("Allow peaceful mobs to drop cursed hearts.",
                            "If you want to customize drops beyond simply turning them off, you must use a data pack to override the peaceful drops loot table.")
                    .define("item.bonus_drops.peaceful_mobs_drop_cursed_hearts", true);
            crystalDropChance = builder
                    .comment("The chance (out of 1.0, without looting) that a hostile mob will roll a drop from the random crystals loot pool.",
                            "If you want to customize drops beyond this, you must use a data pack to override the loot tables!")
                    .defineInRange("item.crystal_drops.hostile_chance.base", 0.06, 0.0, 1.0);
            crystalDropChanceLootingBonus = builder
                    .comment("The bonus per level of looting that the base chance is increased for crystal drops.",
                            "If you want to customize drops beyond this, you must use a data pack to override the loot tables!")
                    .defineInRange("item.crystal_drops.hostile_chance.looting_bonus", 0.005, 0.0, 1.0);
            crystalDropCooldown = builder
                    .comment("The amount of time (in minutes) after getting a random crystal drop before another can be found.",
                            "This does not affect guaranteed crystal drops, like those from blights and bosses.")
                    .defineInRange("item.crystal_drops.cooldown_time", 10.0, 0.0, 1440.0);

            difficultyMeterShowExactValue = builder
                    .comment("If set to true, the difficulty meter will display the exact difficulty value instead of a loose percentage")
                    .define("item.difficulty_meter.show_exact_value", false);

            healthBoosterTonicIncreaseAmount = builder
                    .comment("The amount that health booster tonics (or heart crystals when using simple attribute boosters) will increase health")
                    .comment("1 heart = 2 health")
                    .defineInRange("item.attribute_boosters.change_amount.health", 2.0, -999999, 999999);
            powerBoosterTonicIncreaseAmount = builder
                    .comment("The amount that power booster tonics (or power crystals when using simple attribute boosters) will increase attack damage")
                    .defineInRange("item.attribute_boosters.change_amount.power", 0.5, -999999, 999999);
            arrowPowerBoosterTonicIncreaseAmount = builder
                    .comment("The amount that arrow power booster tonics (or archer crystals when using simple attribute boosters) will increase arrow damage")
                    .defineInRange("item.attribute_boosters.change_amount.arrow_power", 0.25, -999999, 999999);
            speedBoosterTonicIncreaseAmount = builder
                    .comment("The amount that speed booster tonics (or wing crystals when using simple attribute boosters) will increase movement speed")
                    .comment("Small numbers produce big results, change with caution!")
                    .defineInRange("item.attribute_boosters.change_amount.speed", 0.01, -999999, 999999);



            final double minMaxDifficulty = 999_999;
            difficultyPlayerInitial = builder
                    .comment("The starting difficulty for new players")
                    .defineInRange("difficulty.player_difficulty.initial", 0, -minMaxDifficulty, minMaxDifficulty);
            difficultyPlayerMax = builder
                    .comment("The highest value that a player's stored difficulty can reach.",
                            "The stored value is changed by the per second mutator, difficulty mutator items, and commands.",
                            "To cap the final player difficulty (after the player difficulty expression), use expression_max.")
                    .defineInRange("difficulty.player_difficulty.max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyPlayerMin = builder
                    .comment("The lowest value that a player's stored difficulty can reach.",
                            "To limit the final player difficulty (after the player difficulty expression), use expression_min.")
                    .defineInRange("difficulty.player_difficulty.min", 0, -minMaxDifficulty, minMaxDifficulty);
            difficultyPlayerExpressionMax = builder
                    .comment("The highest value that the player difficulty expression can return.",
                            "This is the player difficulty used for mobs and shown by the difficulty meter.")
                    .defineInRange("difficulty.player_difficulty.expression_max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyPlayerExpressionMin = builder
                    .comment("The lowest value that the player difficulty expression can return.")
                    .defineInRange("difficulty.player_difficulty.expression_min", 0, -minMaxDifficulty, minMaxDifficulty);

            difficultyBossMax = builder
                    .comment("The highest value that a boss mob's difficulty can reach")
                    .defineInRange("difficulty.boss_difficulty.max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyBossMin = builder
                    .comment("The lowest value that a boss mob's difficulty can reach")
                    .defineInRange("difficulty.boss_difficulty.min", 0, -minMaxDifficulty, minMaxDifficulty);

            difficultyHostileMax = builder
                    .comment("The highest value that a hostile mob's difficulty can reach")
                    .defineInRange("difficulty.hostile_difficulty.max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyHostileMin = builder
                    .comment("The lowest value that a hostile mob's difficulty can reach")
                    .defineInRange("difficulty.hostile_difficulty.min", 0, -minMaxDifficulty, minMaxDifficulty);

            difficultyPeacefulMax = builder
                    .comment("The highest value that a peaceful mob's difficulty can reach")
                    .defineInRange("difficulty.peaceful_difficulty.max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyPeacefulMin = builder
                    .comment("The lowest value that a peaceful mob's difficulty can reach")
                    .defineInRange("difficulty.peaceful_difficulty.min", 0, -minMaxDifficulty, minMaxDifficulty);

            difficultyLocalMax = builder
                    .comment("The highest difficulty that can be computed and applied to a mob")
                    .defineInRange("difficulty.local_difficulty.max", 250, -minMaxDifficulty, minMaxDifficulty);
            difficultyLocalMin = builder
                    .comment("The lowest difficulty that can be computed and applied to a mob")
                    .defineInRange("difficulty.local_difficulty.min", 0, -minMaxDifficulty, minMaxDifficulty);

            advancementWeightTask = builder
                    .comment("How much each completed task advancement counts toward ADVANCEMENT_COUNT() and ADVANCEMENT_RATIO() in expressions.",
                            "Only advancements shown on the advancement screen are counted (recipe unlocks are not). Set to 0 to ignore this type.")
                    .defineInRange("difficulty.advancements.weight.task", 1.0, 0.0, 1000.0);
            advancementWeightGoal = builder
                    .comment("How much each completed goal advancement counts toward ADVANCEMENT_COUNT() and ADVANCEMENT_RATIO() in expressions.")
                    .defineInRange("difficulty.advancements.weight.goal", 2.0, 0.0, 1000.0);
            advancementWeightChallenge = builder
                    .comment("How much each completed challenge advancement counts toward ADVANCEMENT_COUNT() and ADVANCEMENT_RATIO() in expressions.")
                    .defineInRange("difficulty.advancements.weight.challenge", 5.0, 0.0, 1000.0);

            notifyOfAttributeChangesOnDeath = builder
                    .comment("Send a message to players if their attributes change after dying")
                    .define("notifications.attribute_changes.on_death", true);
            notifyOfAttributeChangesOnSleep = builder
                    .comment("Send a message to players if their attributes change after sleeping")
                    .define("notifications.attribute_changes.on_sleep", true);
            notifyOfAttributeChangesOnMobKill = builder
                    .comment("Send a message to players if their attributes change after killing a non-boss mob")
                    .define("notifications.attribute_changes.on_mob_kill", true);
            notifyOfAttributeChangesOnBossKill = builder
                    .comment("Send a message to players if their attributes change after killing a boss")
                    .define("notifications.attribute_changes.on_boss_kill", true);

            blightsMakeGiants = builder
                    .comment("Increase the size of blight mobs if they are in the `powerscale:blights/make_giant` tag.",
                            "By default, this makes some types of blight zombies into giants.")
                    .define("difficulty.blight.make_giants", true);
            blightsStrikeWithLightning = builder
                    .comment("Strike mobs with lightning if they are in the `powerscale:blights/strike_with_lightning` tag.",
                            "This has the same effect as supercharge_creepers, but is limited to entities in the tag.")
                    .define("difficulty.blight.strike_with_lightning", true);
            blightsSuperchargeCreepers = builder
                    .comment("Supercharge blight creepers, making their explosions more powerful.",
                            "This should affect modded creepers.")
                    .define("difficulty.blight.supercharge_creepers", true);

            playerTimeUntilIdle = builder
                    .comment("The time (in seconds) until a player is considered idle, which affects the per second difficulty mutator.",
                            "Set to 0 to disable idling.")
                    .defineInRange("difficulty.player.time_until_idle", 120, 0, Integer.MAX_VALUE);
            sendIdleNotification = builder
                    .comment("Notify a player when they become idle")
                    .define("difficulty.player.send_idle_notification", true);

            playerDifficultyModifier = expressionConfig(
                    builder,
                    "difficulty.player_difficulty.expression",
                    "value",
                    "(EvalEx) The expression that returns a player's difficulty value.",
                    "By default, this simply gets the value stored on the player. It can be changed to incorporate different functions if desired.",
                    "For example, to make advancements count toward difficulty: \"value + 0.5 * ADVANCEMENT_COUNT()\" or \"value + 100 * ADVANCEMENT_RATIO()\"",
                    "ADVANCEMENT_COUNT() is the weighted number of completed advancements. ADVANCEMENT_RATIO() is the weighted fraction completed (0 to 1). Weights are set under difficulty.advancements."
            );
            difficultyMutatorPerSecond = expressionConfig(
                    builder,
                    "difficulty.player_difficulty.mutator.per_second",
                    "difficulty + 0.0011575 * IDLE_MULTIPLIER(0.5)",
                    "(EvalEx) The expression that modifies a player's difficulty every second"
            );
            blightSpawnChanceHostile = expressionConfig(
                    builder,
                    "difficulty.blight.spawn_chance.hostile",
                    "IF(level >= 30, 0.00006 * level, 0)",
                    "(EvalEx) The expression that determines the chance of a hostile mob spawning as a blight.",
                    "The default expression prevents blights from spawning if the mob has a power level less than 30."
            );
            blightSpawnChancePeaceful = expressionConfig(
                    builder,
                    "difficulty.blight.spawn_chance.peaceful",
                    "0",
                    "(EvalEx) The expression that determines the chance of a peaceful mob spawning as a blight.",
                    "The default expression gives no chance of peaceful mobs spawning as blights."
            );
            blightSpawnChanceBoss = expressionConfig(
                    builder,
                    "difficulty.blight.spawn_chance.boss",
                    "0",
                    "(EvalEx) The expression that determines the chance of a boss mob spawning as a blight.",
                    "The default expression gives no chance of boss mobs spawning as blights."
            );
            localDifficultyFromPlayers = expressionConfig(
                    builder,
                    "difficulty.local_difficulty.parts.from_players",
                    "WEIGHTED_AVERAGE_PLAYER_DIFFICULTY(256)"
            );
            localDifficultyFromLocation = expressionConfig(
                    builder,
                    "difficulty.local_difficulty.parts.from_distance",
                    "0.0025 * DISTANCE_FROM_SPAWN() + 0.25 * DEPTH_BELOW(64)"
            );
            localDifficultyLunarMultipliers = expressionConfig(
                    builder,
                    "difficulty.local_difficulty.parts.lunar_multipliers",
                    "LUNAR_CYCLES(1.1, 1.075, 1.05, 1.0, 0.95, 1.0, 1.05, 1.075)"
            );
            localDifficultyGroupBonus = expressionConfig(
                    builder,
                    "difficulty.local_difficulty.parts.group_bonus",
                    "1 + 0.05 * (LOCAL_PLAYER_COUNT(128) - 1)"
            );
            localDifficultyUseOverride = builder
                    .comment("If enabled, local difficulty will be calculated using the override expression. Otherwise, difficulty is calculated using the expressions under \"parts\", with each part being added/multiplied together in a specific order.",
                            "Use the override expression only if you need very fine control over how difficulty is calculated.")
                    .define("difficulty.local_difficulty.use_override", false);
            localDifficultyOverride = expressionConfig(
                    builder,
                    "difficulty.local_difficulty.override_expression",
                    "(" + localDifficultyFromPlayers.getConfigDefault()
                            + " + " + localDifficultyFromLocation.getConfigDefault()
                            + ") * " + localDifficultyLunarMultipliers.getConfigDefault()
                            + " * (" + localDifficultyGroupBonus.getConfigDefault()
                            + ")",
                    "(EvalEx) The expression that calculates local (mob) difficulty.",
                    "Only used when \"use_override\" is set to true. Otherwise, the expressions under \"parts\" are used instead."
            );

            playerLevelCurve = expressionConfig(
                    builder,
                    "player.levelCurve",
                    "500(level * level) - 500*level",
                    "(EvalEx) The expression that computes the SP required to reach a given level",
                    "This is currently unused and may or may not be used in the future..."
            );

            defaultScalingAttributeArrowDamage = new ScalingAttributeConfigSet(
                    builder,
                    "scaling_attributes.arrow_damage",
                    "0.1 * (level - 1)",
                    "0.0",
                    "0.1 * (level - 1)",
                    "0.15 * (level - 1)",
                    "0.0",
                    "0.15 * (level - 1)",
                    "value",
                    "value",
                    "value",
                    "value"
            );
            defaultScalingAttributeAttackDamage = new ScalingAttributeConfigSet(
                    builder,
                    "scaling_attributes.attack_damage",
                    "0.1 * (level - 1)",
                    "0.0",
                    "0.1 * (level - 1)",
                    "0.17 * (level - 1)",
                    "0.0",
                    "0.17 * (level - 1)",
                    "value",
                    "value",
                    "value",
                    "value"
            );
            defaultScalingAttributeMaxHealth = new ScalingAttributeConfigSet(
                    builder,
                    "scaling_attributes.max_health",
                    "REDUCED_SCALING(0.375 * (level - 1), 0.5, 20)",
                    "REDUCED_SCALING(0.125 * (level - 1), 0.5, 20)",
                    "REDUCED_SCALING(0.375 * (level - 1), 0.5, 20)",
                    "REDUCED_SCALING(0.625 * (level - 1), 0.5, 20)",
                    "REDUCED_SCALING(0.175 * (level - 1), 0.5, 20)",
                    "REDUCED_SCALING(0.625 * (level - 1), 0.5, 20)",
                    "value",
                    "value",
                    "value",
                    "value"
            );
            defaultScalingAttributeMovementSpeed = new ScalingAttributeConfigSet(
                    builder,
                    "scaling_attributes.movement_speed",
                    "base_value * 0.05 * FLOOR((level - 51) / 50)",
                    "0.0",
                    "0.0",
                    "base_value * 1.2",
                    "base_value * 0.08",
                    "0.0",
                    "value",
                    "value",
                    "value - MAX(0.01, value / 4)",
                    "value"
            );

            playerStartingHealthOverride = builder
                    .comment("Overrides the player's starting health in new worlds. Only applies to newly spawned players.",
                            "If set to zero, this option is ignored.",
                            "Vanilla player health is 20 (equal to 10 hearts)")
                    .defineInRange("scaling_attributes.max_health.player.starting_amount", 0.0, 0.0, Integer.MAX_VALUE);
        }

        private ConfiguredExpression expressionConfig(ModConfigSpec.Builder builder, String path, String expressionString, String... comments) {
            return new ConfiguredExpression(
                    builder
                            .comment(comments)
                            .define(path, expressionString)
            );
        }
    }

    public static final class Client {
        private Client(ModConfigSpec.Builder builder) {
        }
    }

    public static final class Server {
        public final ModConfigSpec.BooleanValue quickToggleDifficulty;
        public final ModConfigSpec.BooleanValue quickToggleScalingAttributes;

        public final ModConfigSpec.ConfigValue<PowerLevelDisplayHandler.ConfigType> powerLevelDisplayRestriction;
        public final ModConfigSpec.IntValue powerLevelDisplayRange;

        private Server(ModConfigSpec.Builder builder) {
            quickToggleDifficulty = builder
                    .comment("Enables the difficulty system, which makes mobs progressively stronger over time")
                    .define("quick_toggles.difficulty", true);
            quickToggleScalingAttributes = builder
                    .comment("Enables the scaling attribute system, which allows players and mobs to gain attribute bonuses, such as extra health and attack damage")
                    .define("quick_toggles.scaling_attributes", true);

            powerLevelDisplayRestriction = builder
                    .comment("Determines when a player can view a mob's level. By default, levels are only displayed when looking through a spyglass.",
                            "NEVER: Nothing is displayed",
                            "USING_ITEM: Only displayed when the player is using an item in the powerscale:power_level_detectors tag (must be an item with a use action)",
                            "HOLDING_ITEM: Only displayed when the player is holding an item in the powerscale:power_level_detectors tag (any item will work)",
                            "ALWAYS: Levels are always displayed")
                    .define("power_level_display.restriction", PowerLevelDisplayHandler.ConfigType.USING_ITEM);
            powerLevelDisplayRange = builder
                    .comment("The range that a mob's level can be seen from (depending on restriction)")
                    .defineInRange("power_level_display.range", 100, 0, 256);
        }
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent.Loading event) {
        PowerScale.LOGGER.info("Config loading :)");
    }

    @SubscribeEvent
    static void onReload(final ModConfigEvent.Reloading event) {
        PowerScale.LOGGER.info("Config reloading :)");
    }
}
