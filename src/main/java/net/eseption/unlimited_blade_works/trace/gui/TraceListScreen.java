package net.eseption.unlimited_blade_works.trace.gui;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class TraceListScreen extends Screen {

    private static final Component TITLE = Component.translatable("gui.unlimited_blade_works.trace_list_screen.title");
    private static final Component TRACES = Component.translatable("gui.unlimited_blade_works.trace_list_screen.traced_weapons");
    private static final Component CURRENT_TRACES = Component.translatable("gui.unlimited_blade_works.trace_list_screen.current_traced");
    private static final Component QUICK_TRACES = Component.translatable("gui.unlimited_blade_works.trace_list_screen.quick_traces");
    private static final ResourceLocation BACKGROUND = new ResourceLocation(Unlimited_blade_works.MODID, "textures/gui/trace_list_screen.png");

    private final int imageWidth, imageHeight;
    private int leftPos, topPos;
    private final Player player;

    public TraceListScreen(Player player) {
        super(TITLE);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.player = player;
    }

    @Override
    protected void init() {
        super.init();

        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        //null check
        if (this.minecraft == null) return;
        if (this.minecraft.level == null) return;

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        List<ItemStack> weaponList = ubw.getTracedWeapons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        //null checks and gather vals
        if (this.minecraft == null) return;

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //render image
        renderBackground(graphics);
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        //super.render(graphics, mouseX, mouseY, partialTicks);

        //title
        graphics.drawString(this.font, TITLE, this.leftPos + 70, this.topPos + 7, 0x404040, false);

        //TraceList Item Renderer
        List<ItemStack> weaponList = ubw.getTracedWeapons();

        int xOffset = 10;
        int yOffset = 25;

        //traced weapons
        graphics.drawString(this.font, TRACES, this.leftPos + 10, this.topPos + 15, 0x404040, false);

        //5 x Y trace weapon grid
        for (int i = 0; i < weaponList.size(); i++) {
            ItemStack weapon = weaponList.get(i);
            //simular to null check, should never happen
            if (weapon == ItemStack.EMPTY) continue;
            if (weapon.getItem() == Items.AIR) continue;

            //Weapon Grid Size
            int column = i % 5;
            int row = i / 5;

            //x and y using default item slot size
            int x = this.leftPos + xOffset + (column * 18);
            int y = this.topPos + yOffset + (row * 18);

            graphics.renderFakeItem(weapon, x, y);
        }

        //tooltip render
        for (int i = 0; i < weaponList.size(); i++) {
            ItemStack weapon = weaponList.get(i);
            if (weapon == ItemStack.EMPTY) continue;
            if (weapon.getItem() == Items.AIR) continue;

            int column = i % 5;
            int row = i/ 5;

            int x = this.leftPos + xOffset + (column * 18);
            int y = this.topPos + yOffset + (row * 18);

            //gets bounds for tooltip popup
            if (mouseX >= x && mouseX < x + 16
            && mouseY >= y && mouseY < y + 16) {
                graphics.renderTooltip(this.font, weapon, mouseX, mouseY);
            }
        }

        //CurrentTrace Item Renderer
        ItemStack currentTrace = ubw.getCurrentTrace().copy();

        int tracedX = this.leftPos + 100;
        int tracedY = this.topPos + 50;

        //current trace
        graphics.drawString(this.font, CURRENT_TRACES, this.leftPos + 70, this.topPos + 70, 0x404040, false);

        graphics.renderFakeItem(currentTrace, tracedX, tracedY);
        if (mouseX >= tracedX && mouseX < tracedX + 16
                && mouseY >= tracedY && mouseY < tracedY + 16) {
            graphics.renderTooltip(this.font, currentTrace, mouseX, mouseY);
        }

        //QuickTrace Item Renderer
        ItemStack[] quickTraces = ubw.getQuickTraces().clone();

        int xOff = 140;
        int yOff = 25;

        //quick trace
        graphics.drawString(this.font, QUICK_TRACES, this.leftPos + 107, this.topPos + 90, 0x404040, false);

        for (int i = 0; i < quickTraces.length; i++) {
            ItemStack weapon = quickTraces[i];
            if (weapon == ItemStack.EMPTY) continue;
            if (weapon.getItem() == Items.AIR) continue;

            int x = this.leftPos + xOff;
            int y = this.topPos + (yOff * (1+ i));

            graphics.renderFakeItem(weapon, x, y);
        }

        for (int i = 0; i < quickTraces.length; i++) {
            ItemStack weapon = quickTraces[i];
            if (weapon == ItemStack.EMPTY) continue;
            if (weapon.getItem() == Items.AIR) continue;

            int x = this.leftPos + xOff;
            int y = this.topPos + (yOff * (1+ i));

            if (mouseX >= x && mouseX < x + 16
                    && mouseY >= y && mouseY < y + 16) {
                graphics.renderTooltip(this.font, weapon, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {








        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isMouseOver(double p_96595_, double p_96596_) {
        return super.isMouseOver(p_96595_, p_96596_);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
