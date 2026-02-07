package com.funtime.visuals.cosmetic;

import com.funtime.visuals.registry.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class CosmeticItem extends Item {
    private final CosmeticType type;

    public CosmeticItem(CosmeticType type, Settings settings) {
        super(settings);
        this.type = type;
    }

    public CosmeticType getType() {
        return type;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        
        if (!world.isClient) {
            PlayerCosmeticData data = PlayerCosmeticData.get(user);
            String cosmeticId = com.funtime.visuals.registry.ModItems.getCosmeticId(this);
            
            if (cosmeticId != null) {
                data.setCosmetic(type, cosmeticId);
                world.playSound(null, user.getX(), user.getY(), user.getZ(), 
                        ModSounds.COSMETIC_EQUIP, SoundCategory.PLAYERS, 0.5f, 1.0f);
                
                if (!user.isCreative()) {
                    stack.decrement(1);
                }
                
                return TypedActionResult.success(stack);
            }
        }
        
        return TypedActionResult.pass(stack);
    }

    public boolean canEquip(PlayerEntity player) {
        return true;
    }

    public void onEquip(PlayerEntity player) {
    }

    public void onUnequip(PlayerEntity player) {
    }

    public void tick(PlayerEntity player) {
    }
}
