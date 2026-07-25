package net.eseption.unlimited_blade_works.trace;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncTraceClientPacket;
import net.eseption.unlimited_blade_works.util.ExplosionGeneratorUtil;
import net.eseption.unlimited_blade_works.util.ManaUsageUtil;
import net.eseption.unlimited_blade_works.util.PlayerRaycastUtils;
import net.eseption.unlimited_blade_works.util.PlayerSyncUtil;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;

import java.util.List;

//dual behaviour, correct inputs for weapon orientation
public class TraceManager {

    //combines below functions to get and set current trace and project into inventory
    public static void traceOn(ServerPlayer player) {

        ItemStack weapon = TraceTracer.traceItemStackOnEntity(player);

        if (weapon == null) {
            return;
        }

        if (!TraceValidation.validateWeapon(weapon, player)) {
            if (!TraceValidation.isInTraceList(weapon, player) && weapon.getItem() != Items.AIR) {
                player.displayClientMessage(Component.literal("What Is That, I Cant Read Its Construction"), true);
                }
            return;
        }

        //update player capability, run trace project
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //Check mana requirement
        if (onCooldown(player, 50)) {
            return;
        }

        //only gets unique if mastered ubw
        if (ubw.isMastery()) {
            ubw.addTracedWeapons(weapon);
            //Projects into inventory if current trace is empty
            if (ubw.getCurrentTrace().isEmpty()) {
                ubw.setCurrentTrace(weapon);
                projectTraceInventory(player);
            }
            player.displayClientMessage(Component.literal("Trace On: Analyse Construction, Assimilation Complete"), true);
            //gets default
        } else {
            //Projects into inventory if current trace is empty
            ubw.addTracedWeapons(weapon.getItem().getDefaultInstance());
            if (ubw.getCurrentTrace().isEmpty()) {
                ubw.setCurrentTrace(weapon.getItem().getDefaultInstance());
                projectTraceInventory(player);
            }
            player.displayClientMessage(Component.literal("Trace On: Analyse Construction"), true);
        }

        //update on client
        ModMessages.sendToPlayer(
                new SyncTraceClientPacket(ubw),
                player
        );
    }

    //creates trace in inventory or if shifting starts dual wielding
    //Mana cost 25
    public static void projectTraceInventory(ServerPlayer player) {

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //check mana requirement
        if (onCooldown(player, 25)) {
            return;
        }

        //mana consume with double check
        if (!ManaUsageUtil.consumeMana(ubw.getUbwType(), 10, player)) {
            return; // Halted due to lack of mana
        }

        //get current trace if not empty and apply changes based on player features
        if(!ubw.getCurrentTrace().isEmpty()) {
            ItemStack tracedWeapon = ubw.getCurrentTrace();

            if(tracedWeapon.isEmpty()) return;

            ItemStack projection = tracedWeapon.copy();

            if (ubw.isMastery()) {
                if(projection.isEnchantable()) {
                    projection.enchant(Enchantments.SHARPNESS, 5);
                }
            }

            if(projection.isDamageableItem()) {
                projection.setDamageValue(projection.getMaxDamage() - 8);
            }

            //if shifting will grab dual weapons, special cases apply
            if (player.isShiftKeyDown()) {

                if(projection.isDamageableItem()) {
                    projection.setDamageValue(projection.getMaxDamage() - 16);
                }

                projectTraceDualInventory(player, projection, projection, ubw);
                //else default behaviour
            } else {

                ItemStack tempMain;

                //replace mainhand item or add to inventory / drop at feet
                if (player.getMainHandItem().getItem() == Items.AIR || player.getMainHandItem() == ItemStack.EMPTY) {
                    player.setItemSlot(EquipmentSlot.MAINHAND, projection);
                } else {

                    //hand is occupied, move item to free slot
                    int freeSlot = player.getInventory().getFreeSlot();

                    if (freeSlot != -1) {
                        player.getInventory().add(freeSlot, player.getMainHandItem().copy());

                        player.setItemSlot(EquipmentSlot.MAINHAND, projection);
                    } else {
                        tempMain = player.getMainHandItem();
                        player.setItemSlot(EquipmentSlot.MAINHAND, projection);
                        player.drop(tempMain, false, false);
                    }
                }

                //player.displayClientMessage(Component.literal("Trace On"), true);
                player.sendChatMessage(OutgoingChatMessage.create(PlayerChatMessage.system("Trace On")), true, ChatType.bind(ChatType.SAY_COMMAND, player));
                ubw.setCooldown(1 * 20);
            }
        }
    }

    //projects dual traces and accounts for special weapons (due to correct itemstack behaviour only one weapon is actually there if it is two same itemstacks)
    public static void projectTraceDualInventory(ServerPlayer player, ItemStack mainHandProjection, ItemStack offHandProjection, UBWPlayerCapability ubw) {
        ItemStack tempMain;
        ItemStack tempOff;

        int manaConsumeNum = 20;

        //checker for unique dual wield weapons
        //if WeaponSpecialtyContainerUtil.contains(mainHandProjection)
        //if (mainHandProjection == ModItems.Kanshou_And_Byakuya) {} else {
        //update manaConsumeNum  = 5
        //Update manaConsumeNum = 2950 Excalibur
        //item kills player on use after tick amount of time

        //check mana requirement
        if (onCooldown(player, 20)) {
            return;
        }

        //mana consume with double check
        if (!ManaUsageUtil.consumeMana(ubw.getUbwType(), manaConsumeNum, player)) {
            return; // Halted due to lack of mana
        }

        //If both hands are empty sets items in hand to weapons
        if (player.getMainHandItem().getItem() == Items.AIR || player.getMainHandItem() == ItemStack.EMPTY &&
        player.getOffhandItem().getItem() == Items.AIR || player.getOffhandItem() == ItemStack.EMPTY) {
            player.setItemSlot(EquipmentSlot.MAINHAND, mainHandProjection);
            player.setItemSlot(EquipmentSlot.OFFHAND, offHandProjection);
        } else {
            //if either are not empty move ItemStacks and then do the above
            tempMain = player.getMainHandItem();
            tempOff = player.getOffhandItem();

            int freeSlot = player.getInventory().getFreeSlot();

            //has space
            if (freeSlot != -1) {

                //add item copy then set hand to weapon

                //Mainhand
                if (tempMain.getItem() != Items.AIR || tempMain != ItemStack.EMPTY) {
                    player.getInventory().add(freeSlot, tempMain.copy());
                    player.setItemSlot(EquipmentSlot.MAINHAND, mainHandProjection);
                }

                freeSlot = player.getInventory().getFreeSlot();

                //still has space
                if (freeSlot != -1) {
                    //Offhand
                    if (tempOff.getItem() != Items.AIR || tempOff != ItemStack.EMPTY) {
                        player.getInventory().add(freeSlot, tempOff.copy());
                        player.setItemSlot(EquipmentSlot.OFFHAND, offHandProjection);
                    }
                } else {
                    player.setItemSlot(EquipmentSlot.OFFHAND, offHandProjection);
                    player.drop(tempOff, true, true);
                }
            } else {
                player.setItemSlot(EquipmentSlot.MAINHAND, mainHandProjection);
                player.setItemSlot(EquipmentSlot.OFFHAND, offHandProjection);
                player.drop(tempMain, true, true);
                player.drop(tempOff, true, true);
            }
        }

        player.sendChatMessage(OutgoingChatMessage.create(PlayerChatMessage.system("Trace On")), true, ChatType.bind(ChatType.SAY_COMMAND, player));
        ubw.setCooldown(2 * 20);
    }

    //change end
    public static void projectTraceWorld(ServerPlayer player) {

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        if(ubw.getTracedWeapons().isEmpty()) return;

        //Check mana requirement
        if (onCooldown(player, 60)) {
            return;
        }

        //Mana
        if (!ManaUsageUtil.consumeMana(ubw.getUbwType(), 10*5, player)) {
            return; // Halted due to lack of mana
        }

        //Trace Number
        int traceAmount = 1;
        switch (ubw.getUbwType()) {
            case ARCHER ->
                traceAmount = ubw.isMastery() ? 8 : 5;
            case SHIROU ->
                    traceAmount = ubw.isMastery() ? 8 : 3;
            case OATH_UNDER_SNOW ->
                    traceAmount = ubw.isMastery() ? 12 : 8;
        }

        if (ubw.isUbwActive()) {
            traceAmount += 5;
        }

        RandomSource random = player.level().random;

        ItemStack weaponProjection;
        //Need look correction
        Vec3 playerLook = player.getLookAngle(); //new Vec3(player.getXRot(), player.yBodyRot, 0);

        //Fires multiple of the same weapon from quick-slot 1, if shifting will fire from all quick-slots
        //currently not set to traced weapons for testing
        if (!player.isShiftKeyDown()) {
            for (int i = 0; i < traceAmount; i++) {
                //random projection from list
                weaponProjection = ubw.getQuickTraceAt(0).copy(); // ubw.getTracedWeapons().get(0).copy();

                //ensures weapon is not air
                if (weaponProjection != ItemStack.EMPTY) {

                    //mastery sharpness bonus
                    if (ubw.isMastery()) {
                        if (weaponProjection.isEnchantable()) {
                            weaponProjection.enchant(Enchantments.SHARPNESS, 5);
                        }
                    }

                    if (!player.level().isClientSide()) {

                        //correct weapon summoning
                        RMSwordEntity rmProjection = new RMSwordEntity(
                                player.level(),
                                randomPosition(player),
                                player,
                                weaponProjection,
                                new Vec3(player.getYRot(), player.getXRot(), 0),
                                false
                        );
                        //particle effect at location
                        player.level().addFreshEntity(rmProjection);
                    }
                }
            }
        //if shifting
        } else {
            for (int i = 0; i < traceAmount; i++) {
                //random projection from list
                //weaponProjection = ubw.getQuickTraceAt(random.nextInt(ubw.getQuickTraces().length)).copy();
                weaponProjection = ubw.getTracedWeapons().get(random.nextInt(ubw.getTracedWeapons().size()));

                //ensures weapon is not air
                if (weaponProjection != ItemStack.EMPTY) {


                    //mastery sharpness bonus
                    if (ubw.isMastery()) {
                        if (weaponProjection.isEnchantable()) {
                            weaponProjection.enchant(Enchantments.SHARPNESS, 5);
                        }
                    }

                    if (!player.level().isClientSide()) {
                        //weapon summoning
                        RMSwordEntity rmProjection = new RMSwordEntity(
                                player.level(),
                                randomPosition(player),
                                player,
                                weaponProjection,
                                new Vec3(player.getYRot(), player.getXRot(), 0),
                                false
                        );

                        player.level().addFreshEntity(rmProjection);
                    }
                        player.displayClientMessage(Component.literal("Trace On: Production Complete, Projections Stand By"), true);
                }
            }
        }
        ubw.setCooldown(1 * 20);
    }

    //Gets random position for sword spawning above and behind the player
    private static Vec3 randomPosition(ServerPlayer player) {

        RandomSource random = player.level().random;

        double radius = 1 + random.nextDouble() * 2.5;
        double angle = random.nextDouble() * Math.PI * 2;

        double x = player.getX() + Math.cos(angle) * radius;
        double y = player.getY() + 1 + random.nextDouble() * 2.0;
        double z = player.getZ() + Math.sin(angle) * radius;

        return new Vec3(x, y, z);
    }

    //fires nearby projections at delay unless shifting then fires at once
    public static void fireNearbyProjections(ServerPlayer player) {
        //default and augmented ranges for sword projection manipulation
        int size = 5;
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        if (ubw.isUbwActive()) {
            switch (ubw.getUbwType()) {
                case ARCHER -> size = 15;
                case SHIROU -> size = 10;
                case OATH_UNDER_SNOW -> size = 20;
            }
        }

        //checks nearby bounding box for sword entities with player uuid
        List<RMSwordEntity> swordProjections =
            player.level().getEntitiesOfClass(
                    RMSwordEntity.class,
                    player.getBoundingBox().inflate(size),
                    swordEntity -> swordEntity.getCaster().equals(player.getUUID())
            );

        //Gets Target Entity
        Entity entity = PlayerRaycastUtils.getLivingEntityLookedAt(player, ubw.isUbwActive() ? 75 : 30);

        int delay = 2;

        //set entity target else fire at will
        for (RMSwordEntity swordEntity : swordProjections) {
            if(entity != null) {
                swordEntity.setTarget(entity);
            } else {
                //swordEntity.setDeltaMovement(player.getLookAngle());
                //swordEntity.setLookDirection(player.getLookAngle());
            }

            //fires based on a delay and if UBW is active reduces said delay, if shifting fire all at once
            if (!player.isShiftKeyDown()) {
                delay += ubw.isUbwActive() ? 1 : 2;
                swordEntity.setFireDelay(delay);
                swordEntity.fire(entity, player.getLookAngle());
            } else {
                swordEntity.fire(entity, player.getLookAngle());
            }
        }


    }

    public static void setCurrentTrace(ServerPlayer player, ItemStack weapon) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;
        ubw.setCurrentTrace(weapon);
        //update on client
        PlayerSyncUtil.syncTrace(player);
    }

    public static void setQuickTrace(ServerPlayer player, ItemStack weapon, int i) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;
        ubw.setQuickTrace(i, weapon);
        //update on client
        PlayerSyncUtil.syncTrace(player);
    }

    public static void removeQuickTrace(ServerPlayer player, int i) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;
        ubw.setQuickTrace(i, ItemStack.EMPTY);
        //update on client
        PlayerSyncUtil.syncTrace(player);
    }

    public static boolean onCooldown(ServerPlayer player, int manaRequirement) {

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return true;

        if (ubw.getCooldown() > 0) {
            player.displayClientMessage(Component.literal("Circuits Stalling"), true);
            return true;
        }

        if (ubw.getCurrentMana() <= manaRequirement) {
            player.displayClientMessage(Component.literal("Not. Enough. Mana"), true);
            ubw.setCooldown(3 * 20);
            return true;
        }
        return false;
    }

}

/*
Capability (store traced weapons, current trace, quick traces). DONE
TraceScanner (raycast + validation).   DONE
TraceManager (add weapons to the capability). DONE
TraceScreen (36-slot archive with page buttons).
TracePopupScreen (Set Current / Quick Trace / Remove). DONE
QuickTraceOverlay (HUD shortcuts).
Projection system (actually materialize the selected weapon). DONE
Visual effects (tracing aura, projection particles, reconstruction).

src/main/java/net/eseption/unlimited_blade_works/

trace/
│
├── TraceManager.java
├── TraceValidator.java
├── TraceRegistry.java
├── TraceScanner.java
├── TraceProjectionManager.java
│
├── gui/
│   ├── TraceScreen.java
│   ├── TracePopupScreen.java
│   ├── TraceSlot.java
│   └── QuickTraceOverlay.java
│
├── capability/
│   ├── TraceCapability.java
│   ├── TraceCapabilityProvider.java
│   └── TraceCapabilityEvents.java
│
├── data/
│   ├── TraceWeaponData.java
│   ├── TraceWeapon.java
│   └── TraceWeaponLoader.java
│
├── packets/
│   ├── TraceItemPacket.java
│   ├── SetCurrentTracePacket.java
│   ├── SetQuickTracePacket.java
│   └── RemoveTracePacket.java
│
└── render/
    ├── TraceAuraRenderer.java
    ├── TraceEffects.java
    └── ProjectionRenderer.java

resources/

data/ubw/
│
└── trace_weapons/
    ├── kanshou.json
    ├── bakuya.json
    ├── caladbolg.json
    ├── hrunting.json
    ├── durandal.json
    └── ...
*/
