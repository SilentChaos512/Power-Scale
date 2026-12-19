package net.silentchaos512.powerscale.block;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.lib.util.InventoryUtils;
import net.silentchaos512.powerscale.setup.PsMenuTypes;
import net.silentchaos512.powerscale.setup.PsTags;

public class AlchemySetMenu extends AbstractContainerMenu {
    private final Container inventory;
    final ContainerData dataAccess;

    public AlchemySetMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(containerId, playerInventory, new SimpleContainer(3), new SimpleContainerData(2));
    }

    public AlchemySetMenu(int containerId, Inventory playerInventory, Container container, ContainerData dataAccess) {
        super(PsMenuTypes.ALCHEMY_SET.get(), containerId);
        this.inventory = container;
        this.dataAccess = dataAccess;

        checkContainerSize(this.inventory, 3);
        checkContainerDataCount(this.dataAccess, 2);

        addSlot(new BrewSlot(this.inventory, AlchemySetBlockEntity.FLASK_SLOT, 79, 58));
        addSlot(new Slot(this.inventory, AlchemySetBlockEntity.INGREDIENT_SLOT, 79, 17, Slot.Section.INPUT));
        addSlot(new FuelSlot(this.inventory, AlchemySetBlockEntity.FUEL_SLOT, 17, 17));

        this.addDataSlots(this.dataAccess);

        InventoryUtils.createPlayerSlots(playerInventory, 8, 84).forEach(this::addSlot);
    }

    public int getFuel() {
        return this.dataAccess.get(1);
    }

    public int getBrewingTicks() {
        return this.dataAccess.get(0);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return inventory.stillValid(pPlayer);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            stack = itemstack1.copy();

            final int inventorySize = 3;
            final int playerInventoryEnd = inventorySize + 27;
            final int playerHotbarEnd = playerInventoryEnd + 9;

            if (index >= inventorySize) {
                // From player inventory: fuel, brew, or ingredient slot, depending on the item
                boolean moved;
                if (stack.is(PsTags.Items.ALCHEMY_FUELS)) {
                    moved = this.moveItemStackTo(itemstack1, AlchemySetBlockEntity.FUEL_SLOT, AlchemySetBlockEntity.FUEL_SLOT + 1, false);
                } else if (stack.is(PsTags.Items.ALCHEMY_BREWS)) {
                    moved = this.moveItemStackTo(itemstack1, AlchemySetBlockEntity.FLASK_SLOT, AlchemySetBlockEntity.FLASK_SLOT + 1, false);
                } else {
                    moved = this.moveItemStackTo(itemstack1, AlchemySetBlockEntity.INGREDIENT_SLOT, AlchemySetBlockEntity.INGREDIENT_SLOT + 1, false);
                }

                if (!moved) {
                    // Could not go into the alchemy set, so move between the main inventory and hotbar instead
                    if (index < playerInventoryEnd) {
                        moved = this.moveItemStackTo(itemstack1, playerInventoryEnd, playerHotbarEnd, false);
                    } else {
                        moved = this.moveItemStackTo(itemstack1, inventorySize, playerInventoryEnd, false);
                    }
                }

                if (!moved) {
                    return ItemStack.EMPTY;
                }
            } else {
                // From alchemy set to player inventory (including hotbar)
                if (!this.moveItemStackTo(itemstack1, inventorySize, playerHotbarEnd, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemstack1, stack);
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }

        return stack;
    }

    static class FuelSlot extends Slot {
        public FuelSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY, Slot.Section.FUEL);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return pStack.is(PsTags.Items.ALCHEMY_FUELS);
        }
    }

    static class BrewSlot extends Slot {
        public BrewSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY, Slot.Section.RESULT);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return pStack.is(PsTags.Items.ALCHEMY_BREWS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
