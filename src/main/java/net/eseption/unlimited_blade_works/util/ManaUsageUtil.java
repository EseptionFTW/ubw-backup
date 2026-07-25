package net.eseption.unlimited_blade_works.util;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncAllClientPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ManaUsageUtil {

    //uses boolean to make if statements return when mana is out and cast message
    public static boolean consumeMana(UBWType ubwType, int defaultCost, ServerPlayer player) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return false;


        float costModifier = 1.0f;
        if (ubwType != null) {
            switch (ubwType) {
                case ARCHER -> costModifier = 1.0f;
                case SHIROU -> costModifier = 1.2f;
                case OATH_UNDER_SNOW -> costModifier = 1.1f;
            }
        }

        int finalCost = Math.round(defaultCost * costModifier);

        //cant use abilities if it forces UBW to end
        int abilityLimit = ubw.isUbwActive() ? UBWPlayerCapability.UBW_DESTROY_THRESHOLD : 0;

        if (ubw.getCurrentMana() - finalCost >= abilityLimit) {
            ubw.setCurrentMana(ubw.getCurrentMana() - finalCost);

            ModMessages.sendToPlayer(new SyncAllClientPacket(ubw), player);
            return true;
        }

        player.displayClientMessage(Component.literal("Your circuits are failing to cope..."), true);
        return false;
    }
}
