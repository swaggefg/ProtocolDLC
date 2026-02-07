package com.funtime.visuals.cosmetic;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class CosmeticSlot extends Slot {
    private final CosmeticType allowedType;

    public CosmeticSlot(Inventory inventory, int index, int x, int y, CosmeticType type) {
        super(inventory, index, x, y);
        this.allowedType = type;
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        if (stack.isEmpty()) return true;
        if (stack.getItem() instanceof CosmeticItem cosmeticItem) {
            return cosmeticItem.getType() == allowedType;
        }
        return false;
    }

    @Override
    public int getMaxItemCount() {
        return 1;
    }

    @Override
    public void onTakeItem(PlayerEntity player, ItemStack stack) {
        super.onTakeItem(player, stack);
        if (stack.getItem() instanceof CosmeticItem cosmeticItem) {
            cosmeticItem.onUnequip(player);
        }
    }

    @Override
    public void setStack(ItemStack stack) {
        super.setStack(stack);
    }

    public CosmeticType getAllowedType() {
        return allowedType;
    }
}
