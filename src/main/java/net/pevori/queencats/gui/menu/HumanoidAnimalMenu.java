package net.pevori.queencats.gui.menu;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.pevori.queencats.entity.custom.HumanoidAnimalEntity;
import net.pevori.queencats.network.packet.HumanoidScreenHandlerPacketS2C;

public class HumanoidAnimalMenu extends AbstractContainerMenu {
    private final SimpleContainer inventory;
    private final HumanoidAnimalEntity entity;

    public HumanoidAnimalMenu(int syncId, Inventory playerInventory, HumanoidScreenHandlerPacketS2C payload) {
        this(
                syncId,
                playerInventory,
                playerInventory.player.level().getEntity(payload.entityId()) instanceof HumanoidAnimalEntity animal
                        ? animal
                        : null
        );
    }

    public HumanoidAnimalMenu(int syncId, Inventory playerInventory, HumanoidAnimalEntity entity) {
        super(ModMenuTypes.HUMANOID_ANIMAL_MENU, syncId);
        this.entity = entity;

        SimpleContainer entityInventory = entity != null
                ? entity.getInventory()
                : new SimpleContainer(19);
        checkContainerSize(entityInventory, entityInventory.getContainerSize());
        this.inventory = entityInventory;
        this.inventory.startOpen(playerInventory.player);

        this.addSlot(getCustomArmorSlot());
        this.addHumanoidAnimalInventory(this.inventory);
        this.addPlayerInventory(playerInventory);
    }

    private void addHumanoidAnimalInventory(SimpleContainer inventory) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < getInventoryColumns(); ++col) {
                this.addSlot(new Slot(inventory, 1 + col + row * getInventoryColumns(), 62 + col * 18, 18 + row * 18));
            }
        }
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int invSlot) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            int i = this.inventory.getContainerSize();
            if (invSlot < i) {
                if (!this.moveItemStackTo(itemstack1, i, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(1).mayPlace(itemstack1) && !this.getSlot(1).hasItem()) {
                if (!this.moveItemStackTo(itemstack1, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(0).mayPlace(itemstack1)) {
                if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i <= 2 || !this.moveItemStackTo(itemstack1, 2, i, false)) {
                int j = i + 27;
                int k = j + 9;
                if (invSlot >= j && invSlot < k) {
                    if (!this.moveItemStackTo(itemstack1, i, j, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (invSlot >= i && invSlot < j) {
                    if (!this.moveItemStackTo(itemstack1, j, k, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemstack1, j, j, false)) {
                    return ItemStack.EMPTY;
                }

                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.inventory.stillValid(pPlayer);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.inventory.stopOpen(player);
    }

    public HumanoidAnimalEntity getEntity() {
        return entity;
    }

    public int getInventoryColumns() {
        return 6;
    }

    public Slot getCustomArmorSlot() {
        return new Slot(inventory, 0, 8, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isValidArmor(stack);
            }

            @Override
            public boolean isActive() {
                return entity != null && entity.hasArmorSlot();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    public boolean isValidArmor(ItemStack itemStack) {
        Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
    }
}