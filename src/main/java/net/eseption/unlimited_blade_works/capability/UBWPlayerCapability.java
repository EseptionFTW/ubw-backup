package net.eseption.unlimited_blade_works.capability;

import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class UBWPlayerCapability {

    //Trace

    private final List<ItemStack> tracedWeapons = new ArrayList<>();
    private ItemStack currentTrace = ItemStack.EMPTY;
    private final ItemStack[] quickTraces = new ItemStack[3]; //QuickTrace list of 3, can be duplicates?? don't want to throw a pair of cool swords
    //mastery gives all applicable item stacks sharpness no glint!
    //item must have component attack damage? item must be Item not block, not consumable CTRN + H items

    /*
    Screen layout
    regular screen that displays item stack of trance items
    click on (mouseX, MouseY) for popup
    Choose
    Save As Current Trace
    Add To Quick Trace
    Remove From Trace?? (Instead make the container scrollable?
    Cancel

    Sidebar with list of quicktrace
     */

    //Chanting
    private boolean mastery = false;
    private int cooldown = 0;
    private boolean ubwActive = false;
    private boolean holdingChantKey = false;

    //RealityMarble
    private UBWType ubwType = UBWType.SHIROU; //reset to false
    private boolean hasClashBuff = false; //rename to has buff for both inside and out buffing
    private int duration = 30;
    private boolean insideRealityMarble = false;



    public void copyData(UBWPlayerCapability currentData) {
        this.ubwActive = currentData.ubwActive;
        this.ubwType = currentData.ubwType;
        this.hasClashBuff = currentData.hasClashBuff;
        this.cooldown = currentData.cooldown;
        this.duration = currentData.duration;

        this.insideRealityMarble = currentData.insideRealityMarble;
        this.mastery = currentData.mastery;
        this.holdingChantKey = currentData.holdingChantKey;
    }

    public CompoundTag saveUBWNBT() {
        CompoundTag tag = new CompoundTag();

        tag.putBoolean("UBW_Active", ubwActive);

        tag.putString("UBW_Type", ubwType == null ? "" : ubwType.name());

        tag.putBoolean("ClashBuff", hasClashBuff);
        tag.putInt("Cooldown", cooldown);
        tag.putInt("Duration", duration);
        tag.putBoolean("insideRM", insideRealityMarble);
        tag.putBoolean("Mastery", mastery);
        tag.putBoolean("ChantHeld", holdingChantKey);

        return tag;
    }

    public void loadUBWNBT(CompoundTag tag) {

        ubwActive = tag.getBoolean("UBW_Active");

        String type = tag.getString("UBW_Type");

        if (type.isBlank()) {
            ubwType = null;
        } else {
            try {
                ubwType = UBWType.valueOf(type);
            } catch (IllegalArgumentException e) {
                ubwType = null;
            }
        }

        hasClashBuff = tag.getBoolean("ClashBuff");
        cooldown = tag.getInt("Cooldown");
        duration = tag.getInt("Duration");
        insideRealityMarble = tag.getBoolean("insideRM");
        mastery = tag.getBoolean("Mastery");
        holdingChantKey = tag.getBoolean("ChantHeld");
    }

    public boolean isUbwActive() {
        return ubwActive;
    }

    public void setUbwActive(boolean ubwActive) {
        this.ubwActive = ubwActive;
    }

    public UBWType getUbwType() {
        return ubwType;
    }

    public void setUbwType(UBWType ubwType) {
        this.ubwType = ubwType;
    }

    public boolean isHasClashBuff() {
        return hasClashBuff;
    }

    public void setHasClashBuff(boolean hasClashBuff) {
        this.hasClashBuff = hasClashBuff;
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public boolean isInsideRealityMarble() {
        return insideRealityMarble;
    }

    public void setInsideRealityMarble(boolean insideRealityMarble) {
        this.insideRealityMarble = insideRealityMarble;
    }

    public boolean isMastery() {
        return mastery;
    }

    public void setMastery(boolean mastery) {
        this.mastery = mastery;
    }

    public boolean isHoldingChantKey() {
        return holdingChantKey;
    }

    public void setHoldingChantKey(boolean holdingChantKey) {
        this.holdingChantKey = holdingChantKey;
    }
}
