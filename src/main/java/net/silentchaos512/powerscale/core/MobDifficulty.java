package net.silentchaos512.powerscale.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.silentchaos512.powerscale.Config;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.api.event.SetMobDifficultyEvent;
import net.silentchaos512.powerscale.core.scalingattribute.ScalingAttribute;
import net.silentchaos512.powerscale.network.payload.MobDataPayload;
import net.silentchaos512.powerscale.network.payload.RequestMobDataPayload;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;
import net.silentchaos512.powerscale.setup.PsRegistries;
import net.silentchaos512.powerscale.setup.PsTags;

@EventBusSubscriber(modid = PowerScale.MOD_ID)
public class MobDifficulty {
    private static final ResourceLocation GIANT_BLIGHT_MODIFIER_ID = PowerScale.getId("giant_blight");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        // This covers most mob spawns, such as natural spawns
        trySetDifficultyLevelAndAttributes(event.getEntity());
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        // Try to catch mobs spawned through less common means that don't fire the FinalizeSpawnEvent
        if (event.getEntity() instanceof Mob mob) {
            trySetDifficultyLevelAndAttributes(mob);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityTick(EntityTickEvent.Post event) {
        var entity = event.getEntity();
        var isClientSide = entity.level().isClientSide;
        // Occasionally check for mobs with missing levels
        if (!isClientSide && entity.tickCount % 200 == 0 && entity instanceof Mob mob) {
            // Mob may somehow be missing a level. This respects the quick toggle config and fires SetMobDifficultyEvent.
            trySetDifficultyLevelAndAttributes(mob);
        }

        // On the client, request mob data from the server (needed to see mob levels with spyglass, Jade, etc.)
        // This is also necessary for blight fires to render
        if (!entity.hasData(PsAttachmentTypes.LEVEL) && entity instanceof Mob mob && isClientSide) {
            if (PowerScale.detailedLogging()) {
                PowerScale.LOGGER.debug("Requesting missing data from {} {}", mob.getId(), mob);
            }
            PacketDistributor.sendToServer(new RequestMobDataPayload(mob));
        }
    }

    private static void trySetDifficultyLevelAndAttributes(Mob mob) {
        if (!Config.SERVER.quickToggleDifficulty.get() || mob.level().isClientSide) return;

        if (hasLevelAssignedOrIsExempt(mob)) {
            return;
        }

        final var localDifficulty = DifficultyUtil.getLocalDifficulty(mob.level(), mob.position());
        SetMobDifficultyEvent event = new SetMobDifficultyEvent(mob, localDifficulty);
        NeoForge.EVENT_BUS.post(event);
        setDifficultyAndAttributes(mob, event.getNewDifficulty());
    }

    private static boolean hasLevelAssignedOrIsExempt(Entity entity) {
        return entity.hasData(PsAttachmentTypes.LEVEL) || entity.getType().is(PsTags.EntityTypes.DIFFICULTY_EXEMPT);
    }

    public static void setDifficultyAndAttributes(Mob mob, double difficulty) {
        final var mobDifficulty = DifficultyUtil.setDifficultyClamped(mob, difficulty);
        var level = levelFromDifficulty(mobDifficulty);
        mob.setData(PsAttachmentTypes.LEVEL, level);

        trySetBlight(mob, difficulty, level);

        if (PowerScale.detailedLogging()) {
            PowerScale.LOGGER.info("Setting {} to difficulty {} and level {}", mob.getName().getString(), mobDifficulty, level);
        }

        handleAttributeBoosts(mob, level);
    }

    /**
     * Converts a difficulty value to a power level, which is the difficulty rounded down plus one. Levels are always at
     * least 1, even if the configured minimum difficulty is negative.
     *
     * @param difficulty The difficulty value
     * @return The power level
     */
    public static int levelFromDifficulty(double difficulty) {
        return Math.max(1, (int) difficulty + 1);
    }

    private static void trySetBlight(Mob mob, double difficulty, int level) {
        // Clear any previous blight state, in case the mob is being re-rolled (e.g. difficulty reset command)
        clearBlight(mob);

        if (mob.getType().is(PsTags.EntityTypes.BLIGHT_EXEMPT)) return;

        double chance = EntityGroups.from(mob).getBlightSpawnChance(mob, difficulty, level);
        if (mob.getRandom().nextDouble() < chance) {
            // Mob becomes a blight!
            if (PowerScale.detailedLogging()) {
                PowerScale.LOGGER.debug("Setting mob as blight: {}", mob);
            }
            mob.setData(PsAttachmentTypes.IS_BLIGHT, true);
            applySpecialBlightBonuses(mob, difficulty, level);
        }
    }

    private static void clearBlight(Mob mob) {
        if (mob.hasData(PsAttachmentTypes.IS_BLIGHT)) {
            mob.removeData(PsAttachmentTypes.IS_BLIGHT);
        }
        var scaleAttribute = mob.getAttribute(Attributes.SCALE);
        if (scaleAttribute != null) {
            scaleAttribute.removeModifier(GIANT_BLIGHT_MODIFIER_ID);
        }
    }

    private static void applySpecialBlightBonuses(Mob mob, double difficulty, int powerLevel) {
        if (!(mob.level() instanceof ServerLevel serverLevel)) return;

        // Supercharge creepers or strike with lightning
        if ((Config.COMMON.blightsStrikeWithLightning.get() && mob.getType().is(PsTags.EntityTypes.BLIGHTS_STRIKE_WITH_LIGHTNING))
                || (Config.COMMON.blightsSuperchargeCreepers.get() && mob instanceof Creeper)) {
            var currentHealth = mob.getHealth();
            mob.thunderHit(serverLevel, new LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel));
            mob.setRemainingFireTicks(0);
            mob.setHealth(currentHealth);
        }
        // Giant mobs
        if (Config.COMMON.blightsMakeGiants.get() && mob.getType().is(PsTags.EntityTypes.BLIGHTS_MAKE_GIANT)) {
            var attributeInstance = mob.getAttribute(Attributes.SCALE);
            if (attributeInstance != null) {
                attributeInstance.addOrReplacePermanentModifier(
                        new AttributeModifier(
                                GIANT_BLIGHT_MODIFIER_ID,
                                1.0,
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                        )
                );
            }
        }
    }

    private static void handleAttributeBoosts(Mob mob, int level) {
        if (!Config.SERVER.quickToggleScalingAttributes.get()) return;

        for (ScalingAttribute scalingAttribute : PsRegistries.SCALING_ATTRIBUTE) {
            boostAttribute(mob, level, scalingAttribute);
        }
    }

    private static void boostAttribute(Mob mob, int level, ScalingAttribute scalingAttribute) {
        var attributeInstance = mob.getAttribute(scalingAttribute.attribute());
        if (attributeInstance == null) return;

        double oldValue = attributeInstance.getValue();
        double boostAmount = scalingAttribute.getMobBoost(mob, level);
        ResourceLocation id = PsRegistries.SCALING_ATTRIBUTE.getKey(scalingAttribute);
        var modifier = new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath() + ".level_boost"),
                boostAmount,
                AttributeModifier.Operation.ADD_VALUE
        );
        attributeInstance.addOrReplacePermanentModifier(modifier);
        double newValue = attributeInstance.getValue();

        if (scalingAttribute.attribute().equals(Attributes.MAX_HEALTH)) {
            if (newValue > oldValue) {
                // Heal entity when increasing max health
                float healAmount = (float) (newValue - oldValue);
                mob.heal(healAmount);
            } else if (mob.getHealth() > newValue) {
                // Reduce health to new max
                mob.setHealth((float) newValue);
            }
        }
    }

    public static void onClientSync(Entity entity, MobDataPayload data) {
        entity.setData(PsAttachmentTypes.DIFFICULTY, (double) data.difficulty());
        entity.setData(PsAttachmentTypes.LEVEL, data.level());
        entity.setData(PsAttachmentTypes.IS_BLIGHT, data.isBlight());
    }
}
