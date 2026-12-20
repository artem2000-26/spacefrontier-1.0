package com.spacefrontier;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** The space suit is the full set: helmet, chestplate, leggings and boots. */
public final class SpaceSuit {
    private SpaceSuit() {}

    public static boolean hasFullSuit(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SPACE_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SPACE_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SPACE_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SPACE_BOOTS.get());
    }
}
