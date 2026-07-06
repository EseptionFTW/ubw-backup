package net.eseption.unlimited_blade_works.trace;

import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.eseption.unlimited_blade_works.util.PlayerRaycastUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//trace other sword entities
public class TraceTracer {

    public static ItemStack traceItemStackOnEntity(ServerPlayer player) {
        LivingEntity entity = null;

        //Gets Player if Shifting to trace items in inventory
        if (player.isShiftKeyDown()) {
            entity = player;
        } else {
            entity = PlayerRaycastUtils.getLivingEntityLookedAt(player, 32);
        }

        if (entity == null) return null;

        //entity type swordEntity grab stack

        //Gets mainhand
        ItemStack weapon = entity.getItemBySlot(EquipmentSlot.MAINHAND);

        //If mainhand is empty or weapon in TracedList gets offhand
        if (weapon.getItem() == Items.AIR  || weapon == ItemStack.EMPTY || TraceValidation.isInTraceList(weapon, player)) {
            //gets offhand weapon
            weapon = entity.getItemBySlot(EquipmentSlot.OFFHAND);
        }

        System.out.println(weapon);
        //if weapon is empty validation will assert later
        return weapon;

    }
}
