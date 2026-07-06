package net.eseption.unlimited_blade_works.data.reality;

import net.eseption.unlimited_blade_works.data.arena.UBWType;

public class RealityMarbleClientState {

    private static boolean isInside = false;
    private static UBWType ubwType;
    private static float fogIntensity = 0f;


    public static void setState(boolean state, UBWType type) {
        isInside = state;
        ubwType = type;
    }

    public static void onTick() {
        //goes from max to min value
        float targetIntesnity = isInside ? 1f : 0f;
        //transition speed
        float speed = 0.01f;

        if (fogIntensity < targetIntesnity) {
            fogIntensity = Math.min(targetIntesnity, fogIntensity + speed);
        } else if (fogIntensity > targetIntesnity) {
            fogIntensity = Math.min(targetIntesnity, fogIntensity + 1 - speed);
        }
    }

    public static float getFogIntensity() {
        return fogIntensity;
    }

    public static boolean isInsideRM() {
        return isInside || fogIntensity > 0 ;
    }

    public static UBWType getUbwType() {
        return ubwType;
    }


}
