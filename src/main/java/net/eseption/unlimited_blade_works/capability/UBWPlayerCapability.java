package net.eseption.unlimited_blade_works.capability;

import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class UBWPlayerCapability {

    //Trace
    private List<ItemStack> tracedWeapons = new ArrayList<>();
    private ItemStack currentTrace = ItemStack.EMPTY; //Items.IRON_SWORD.getDefaultInstance();
    private ItemStack[] quickTraces = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    //item must have component attack damage? item must be Item not block, not consumable CTRN + H items

    //Chanting
    private boolean mastery = false;
    private int cooldown = 0;
    private boolean ubwActive = false;
    private boolean holdingChantKey = false;

    //RealityMarble
    //isUnlocked?
    private UBWType ubwType = null;
    private boolean hasClashBuff = false; //rename to has buff for both inside and out buffing
    private boolean insideRealityMarble = false;

    //Mana
    private int currentMana = 2500;
    private int maxMana = 2500;
    public static final int UBW_DESTROY_THRESHOLD = 100;

    public void copyData(UBWPlayerCapability currentData) {
        this.tracedWeapons = currentData.tracedWeapons;
        this.currentTrace = currentData.currentTrace;
        this.quickTraces = currentData.quickTraces;

        this.ubwActive = currentData.ubwActive;
        this.ubwType = currentData.ubwType;
        this.hasClashBuff = currentData.hasClashBuff;
        this.cooldown = currentData.cooldown;

        this.insideRealityMarble = currentData.insideRealityMarble;
        this.mastery = currentData.mastery;
        this.holdingChantKey = currentData.holdingChantKey;

        this.currentMana = currentData.currentMana;
        this.maxMana = currentData.maxMana;
    }

    public CompoundTag saveUBWNBT() {
        CompoundTag tag = new CompoundTag();

        ListTag tracedList = new ListTag();
        for (ItemStack stack : tracedWeapons) {tracedList.add(stack.save(new CompoundTag()));}

        tag.put("TracedWeapons", tracedList);
        tag.put("CurrentTrace", currentTrace.save(new CompoundTag()));

        ListTag quickList = new ListTag();
        for (ItemStack stack : quickTraces) {quickList.add(stack.save(new CompoundTag()));}

        tag.put("QuickTraces", quickList);

        tag.putBoolean("UBW_Active", ubwActive);

        tag.putString("UBW_Type", ubwType == null ? "" : ubwType.name());

        tag.putBoolean("ClashBuff", hasClashBuff);
        tag.putInt("Cooldown", cooldown);
        tag.putBoolean("insideRM", insideRealityMarble);
        tag.putBoolean("Mastery", mastery);
        tag.putBoolean("ChantHeld", holdingChantKey);

        tag.putInt("Mana", currentMana);
        tag.putInt("MaxMana", maxMana);

        return tag;
    }

    public CompoundTag saveTraceNBT() {
        CompoundTag tag = new CompoundTag();

        ListTag tracedList = new ListTag();
        for (ItemStack stack : tracedWeapons) {tracedList.add(stack.save(new CompoundTag()));}

        tag.put("TracedWeapons", tracedList);
        tag.put("CurrentTrace", currentTrace.save(new CompoundTag()));

        ListTag quickList = new ListTag();
        for (ItemStack stack : quickTraces) {quickList.add(stack.save(new CompoundTag()));}

        tag.put("QuickTraces", quickList);

        return tag;
    }

    public CompoundTag saveManaNBT() {
        CompoundTag tag = new CompoundTag();

        tag.putInt("Mana", currentMana);
        tag.putInt("MaxMana", maxMana);

        return tag;
    }

    public void loadUBWNBT(CompoundTag tag) {
        tracedWeapons.clear();
        ListTag tracedList = tag.getList("TracedWeapons", Tag.TAG_COMPOUND);
        for (Tag t : tracedList) {tracedWeapons.add(ItemStack.of((CompoundTag) t));}

        currentTrace = ItemStack.of(tag.getCompound("CurrentTrace"));

        ListTag quickList = tag.getList("QuickTraces", Tag.TAG_COMPOUND);
        for (int i = 0; i < quickTraces.length && i < quickList.size(); i++) {
            quickTraces[i] = ItemStack.of((CompoundTag) quickList.get(i));}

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
        insideRealityMarble = tag.getBoolean("insideRM");
        mastery = tag.getBoolean("Mastery");
        holdingChantKey = tag.getBoolean("ChantHeld");

        currentMana = tag.getInt("Mana");
        maxMana = tag.getInt("MaxMana");
    }

    public void loadTraceNBT(CompoundTag tag) {
        tracedWeapons.clear();
        ListTag tracedList = tag.getList("TracedWeapons", Tag.TAG_COMPOUND);
        for (Tag t : tracedList) {
            tracedWeapons.add(ItemStack.of((CompoundTag) t));
        }

        currentTrace = ItemStack.of(tag.getCompound("CurrentTrace"));

        ListTag quickList = tag.getList("QuickTraces", Tag.TAG_COMPOUND);
        for (int i = 0; i < quickTraces.length && i < quickList.size(); i++) {
            quickTraces[i] = ItemStack.of((CompoundTag) quickList.get(i));
        }
    }

    public void loadManaNBT(CompoundTag tag) {

        currentMana = tag.getInt("Mana");
        maxMana = tag.getInt("MaxMana");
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

    //4 usages
    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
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

    public List<ItemStack> getTracedWeapons() {
        return tracedWeapons;
    }

    public void addTracedWeapons(ItemStack itemStack) {
        tracedWeapons.add(itemStack);
    }

    public void setAllTracedWeapons(List<ItemStack> stacks) {
        this.tracedWeapons = stacks;
    }

    public void removeTracedWeapons(ItemStack itemStack) {
        tracedWeapons.remove(itemStack);
    }

    public ItemStack getCurrentTrace() {
        return currentTrace;
    }

    public void setCurrentTrace(ItemStack currentTrace) {
        this.currentTrace = currentTrace;
    }

    public ItemStack getQuickTraceAt(int i) {
        return quickTraces[i];
    }

    public ItemStack[] getQuickTraces() {
        return quickTraces;
    }

    public void setQuickTrace(int slot, ItemStack stack) {
        if (slot < 0 || slot >= quickTraces.length) return;
        quickTraces[slot] = stack.copy();
    }

    public void setAllQuickTrace(ItemStack[] stacks) {
        this.quickTraces = stacks;
    }

    public void clearQuickTraceAt(int slot) {
        if (slot < 0 || slot >= quickTraces.length) return;
        quickTraces[slot] = ItemStack.EMPTY;
    }

    public int getCurrentMana() {
        return currentMana;
    }

    public void setCurrentMana(int currentMana) {
        this.currentMana = currentMana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }
}
