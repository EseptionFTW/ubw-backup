package net.eseption.unlimited_blade_works.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindingUtils {
    public static final String KEY_CATEGORY_UNLIMITED_BLADE_WORKS = "key.category.unlimited_blade_work";
    public static final String KEY_START_STOP_UBW = "key.unlimited_blade_works.start_stop_ubw";
    public static final String KEY_ACTIVATE_TRACE_ON = "key.unlimited_blade_works.activate_trace_on";
    public static final String KEY_OPEN_TRACE_LIST = "key.unlimited_blade_works.trace_list";
    public static final String KEY_CONSTRUCT_WEAPON = "key.unlimited_blade_works.construct_weapon";
    public static final String KEY_CONSTRUCT_PROJECTIONS = "key.unlimited_blade_works.construct_projections";
    public static final String KEY_FIRE_PROJECTIONS = "key.unlimited_blade_works.fire_projections";

    public static final KeyMapping START_STOP_UBW =
            new KeyMapping(KEY_START_STOP_UBW, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
    public static final KeyMapping ACTIVATE_TRACE_ON =
            new KeyMapping(KEY_ACTIVATE_TRACE_ON, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_TAB, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
    public static final KeyMapping OPEN_TRACE_LIST =
            new KeyMapping(KEY_OPEN_TRACE_LIST, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
    public static final KeyMapping CONSTRUCT_WEAPON =
            new KeyMapping(KEY_CONSTRUCT_WEAPON, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
    public static final KeyMapping CONSTRUCT_PROJECTIONS =
            new KeyMapping(KEY_CONSTRUCT_PROJECTIONS, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
    public static final KeyMapping FIRE_PROJECTIONS =
            new KeyMapping(KEY_FIRE_PROJECTIONS, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, KEY_CATEGORY_UNLIMITED_BLADE_WORKS);
}
