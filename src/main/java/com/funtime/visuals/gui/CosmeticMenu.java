package com.funtime.visuals.gui;

import com.funtime.visuals.cosmetic.CosmeticType;
import com.funtime.visuals.registry.ModItems;
import com.funtime.visuals.registry.ModMenus;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;

import java.util.HashMap;
import java.util.Map;

public class CosmeticMenu extends ScreenHandler {
    private final Inventory inventory;
    private final PlayerEntity player;
    private final CosmeticType currentTab;
    private final Map<CosmeticType, String> selectedCosmetics = new HashMap<>();

    public CosmeticMenu(int syncId, PlayerInventory playerInventory, CosmeticData data) {
        super(ModMenus.COSMETIC_MENU, syncId);
        this.player = playerInventory.player;
        this.currentTab = data.tab();
        this.inventory = new SimpleInventory(54);

        populateInventory();
        setupSlots(playerInventory);
    }

    public CosmeticMenu(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, new CosmeticData(buf));
    }

    private void populateInventory() {
        int slot = 0;
        for (var entry : ModItems.COSMETIC_ITEMS.entrySet()) {
            if (entry.getValue().getType() == currentTab && slot < 54) {
                inventory.setStack(slot++, new ItemStack(entry.getValue()));
            }
        }
    }

    private void setupSlots(PlayerInventory playerInventory) {
        // Cosmetic slots (top rows)
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                int x = 8 + col * 18;
                int y = 18 + row * 18;
                int index = row * 9 + col;
                this.addSlot(new CosmeticSlot(inventory, index, x, y));
            }
        }

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int x = 8 + col * 18;
                int y = 104 + row * 18;
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, x, y));
            }
        }

        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 162));
        }
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            if (slotIndex < 36) {
                // From player to cosmetic
                if (!this.insertItem(stack, 0, 36, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // From cosmetic to player
                if (!this.insertItem(stack, 36, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    public void selectCosmetic(String cosmeticId) {
        selectedCosmetics.put(currentTab, cosmeticId);
        // Apply immediately on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            com.funtime.visuals.cosmetic.CosmeticManager.setCosmetic(serverPlayer, currentTab, cosmeticId);
        }
    }

    public void clearCosmetic() {
        selectedCosmetics.remove(currentTab);
        if (player instanceof ServerPlayerEntity serverPlayer) {
            com.funtime.visuals.cosmetic.CosmeticManager.clearCosmetic(serverPlayer, currentTab);
        }
    }

    public void resetAllCosmetics() {
        selectedCosmetics.clear();
        if (player instanceof ServerPlayerEntity serverPlayer) {
            com.funtime.visuals.cosmetic.CosmeticManager.clearAllCosmetics(serverPlayer);
        }
    }

    public CosmeticType getCurrentTab() {
        return currentTab;
    }

    public String getSelectedCosmetic(CosmeticType type) {
        return selectedCosmetics.getOrDefault(type, "");
    }

    public record CosmeticData(CosmeticType tab) {
        public CosmeticData(PacketByteBuf buf) {
            this(buf.readEnumConstant(CosmeticType.class));
        }

        public void write(PacketByteBuf buf) {
            buf.writeEnumConstant(tab);
        }

        public static final PacketCodec<RegistryByteBuf, CosmeticData> PACKET_CODEC = PacketCodec.of(
                CosmeticData::write,
                CosmeticData::new
        );
    }

    private static class CosmeticSlot extends Slot {
        public CosmeticSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return false; // Don't allow inserting items manually
        }

        @Override
        public boolean canTakeItems(PlayerEntity playerEntity) {
            return false; // Don't allow taking items
        }
    }
}
