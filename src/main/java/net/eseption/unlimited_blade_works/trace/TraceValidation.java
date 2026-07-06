package net.eseption.unlimited_blade_works.trace;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TraceValidation {

    public static boolean validateWeapon(ItemStack weapon, ServerPlayer player) {

        if (weapon.is(Items.AIR)) return false;

        //Is Block Item
        if (weapon.getItem().getClass() == BlockItem.class) return false;

        //No food swords
        if (weapon.isEdible()) return false;

        //not in custom blacklist

        //has attack damage

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return false;

        //copies replica if mastered otherwise only one default instance can be acquired
        for (ItemStack tracedListItem : ubw.getTracedWeapons()) {

            //Checks exact item
            if(ubw.isMastery()) {
                if (ItemStack.isSameItemSameTags(tracedListItem, weapon)) {
                    return false;
                }
                //Checks ItemStack
            } else {

                if (ItemStack.isSameItem(weapon, tracedListItem)) {
                    return false;
                }
            }
        }

        //Necessary End
        return true;
    }

    public static boolean isInTraceList(ItemStack weapon, ServerPlayer player) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        //returns true this time to ignore usages
        if (ubw == null) return true;

        //Goes through entire list
        for (ItemStack tracedListItem : ubw.getTracedWeapons()) {
            //If exact or is any type
            if (ItemStack.isSameItemSameTags(tracedListItem, weapon) || ItemStack.isSameItem(weapon, tracedListItem)) {
                return true;
            }
        }

        //
        return false;
    }

}
