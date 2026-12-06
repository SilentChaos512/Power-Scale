package net.silentchaos512.powerscale.data.loot;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.IntRangePredicate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.silentchaos512.powerscale.core.EntityGroups;
import net.silentchaos512.powerscale.loot.condition.*;
import net.silentchaos512.powerscale.loot.function.StartCrystalCooldownFunction;
import net.silentchaos512.powerscale.setup.PsItems;

import java.util.Optional;

public class EntityLootTables implements LootTableSubProvider {
    private final LootTableSubProvider.Context output;
    private final HolderGetter<Enchantment> enchantments;

    public EntityLootTables(LootTableSubProvider.Context output) {
        this.output = output;
        this.enchantments = output.lookup(Registries.ENCHANTMENT);
    }

    @Override
    public void run() {
        output.accept(
                EntityGroups.HOSTILE.getLootTable(),
                LootTable.lootTable()
                        .withPool(
                                // Always with random chance
                                LootPool.lootPool()
                                        .when(CrystalDropChanceConfig.configWithLootingBonus(enchantments))
                                        .when(CrystalDropWithCooldown.builder())
                                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                        // Only random drops trigger the cooldown
                                        .apply(StartCrystalCooldownFunction.builder())
                                        .add(
                                                LootItem.lootTableItem(PsItems.HEART_CRYSTAL)
                                                        .setWeight(16)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.POWER_CRYSTAL)
                                                        .setWeight(4)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.ARCHER_CRYSTAL)
                                                        .setWeight(2)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.WING_CRYSTAL)
                                                        .setWeight(1)
                                        )
                        )
                        .withPool(
                                // High difficulty level with random chance
                                LootPool.lootPool()
                                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(enchantments, 0.06f, 0.005f))
                                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                        .when(() -> new MobProperties(
                                                Optional.of(IntRangePredicate.lowerBound(70)),
                                                Optional.empty(),
                                                Optional.empty()
                                        ))
                                        .add(
                                                LootItem.lootTableItem(PsItems.ENCHANTED_HEART)
                                                        .setWeight(3)
                                        )
                        )
                        .withPool(
                                // Blights only
                                LootPool.lootPool()
                                        .setRolls(ContextIntProviders.between(2, 4))
                                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                        .when(BlightCrystalDropConfig.builder())
                                        .when(() -> new MobProperties(
                                                Optional.empty(),
                                                Optional.empty(),
                                                Optional.of(true)
                                        ))
                                        .add(
                                                LootItem.lootTableItem(PsItems.HEART_CRYSTAL)
                                                        .setWeight(15)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.POWER_CRYSTAL)
                                                        .setWeight(5)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.ARCHER_CRYSTAL)
                                                        .setWeight(3)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.WING_CRYSTAL)
                                                        .setWeight(2)
                                        )
                                        .add(
                                                EmptyLootItem.emptyItem()
                                                        .setWeight(3)
                                        )
                        )
        );
        output.accept(
                EntityGroups.PEACEFUL.getLootTable(),
                LootTable.lootTable()
                        .withPool(
                                LootPool.lootPool()
                                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(enchantments, 0.06f, 0.005f))
                                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                        .when(PeacefulHeartDropConfig.builder())
                                        .add(
                                                LootItem.lootTableItem(PsItems.CURSED_HEART)
                                        )
                        )
        );
        output.accept(
                EntityGroups.BOSS.getLootTable(),
                LootTable.lootTable()
                        .withPool(
                                LootPool.lootPool()
                                        .setRolls(ContextIntProviders.between(4, 6))
                                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                        .when(BossCrystalDropConfig.builder())
                                        .add(
                                                LootItem.lootTableItem(PsItems.HEART_CRYSTAL)
                                                        .setWeight(13)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.POWER_CRYSTAL)
                                                        .setWeight(5)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.ARCHER_CRYSTAL)
                                                        .setWeight(3)
                                        )
                                        .add(
                                                LootItem.lootTableItem(PsItems.WING_CRYSTAL)
                                                        .setWeight(2)
                                        )
                        )
        );
    }
}
