package net.eseption.unlimited_blade_works.data.chant;

import net.eseption.unlimited_blade_works.data.arena.UBWType;

public class ChantLines {

    public static String[] getChant(UBWType ubwType, boolean mastered) {

        switch (ubwType) {
            case ARCHER -> {
                if (mastered) {
                    return ARCHER_SHORT;
                } else {
                    return ARCHER_LONG;
                }
            }
            case SHIROU -> {
                if (mastered) {
                    return SHIROU_SHORT;
                } else {
                    return SHIROU_LONG;
                }
            }
            case OATH_UNDER_SNOW -> {
                if (mastered) {
                    return OATH_SHORT;
                } else {
                    return OATH_LONG;
                }
            } default -> {
                return new String[0];
            }
        }
    }

    public static final String[] ARCHER_LONG = {
            "I am the bone of my sword",
            "Steel is my body, and fire is my blood",
            "I have created over a thousand blades",
            "Unknown to Death",
            "Nor known to Life",
            "Have withstood pain to create many weapons",
            "But yet, those hands will never hold anything",
            "So as I pray, Unlimited Blade Works"


    };

    public static final String[] ARCHER_SHORT = {
            "I am the bone of my sword",
            "Unknown to Death",
            "Nor known to Life",
            "Unlimited Blade Works"
    };

    public static final String[] SHIROU_LONG = {
            "I am the bone of my sword",
            "Steel is my body, and fire is my blood",
            "I have created over a thousand blades",
            "Unaware of loss",
            "Nor aware of gain",
            "Withstood pain to create weapons, waiting for one’s arrival",
            "I have no regrets. This is the only path",
            "My whole life was, Unlimited Blade Works"
    };

    public static final String[] SHIROU_SHORT = {
            "I am the bone of my sword",
            "Unaware of loss",
            "Nor aware of gain",
            "My whole life was, Unlimited Blade Works"
    };

    public static final String[] OATH_LONG = {
            "I am the bone of my sword",
            "Steel is my body, and fire is my blood",
            "I have created over a thousand blades",
            "Unaware of beginning",
            "Nor aware of the end",
            "Withstood pain with inconsistent weapons, my hands will never hold anything.",
            "Yet, my flame never ends",
            "My whole body was still Unlimited Blade Works"
    };

    public static final String[] OATH_SHORT = {
            "I am the bone of my sword",
            "Unaware of beginning",
            "Nor aware of the end",
            "My whole body was still Unlimited Blade Works"
    };
}
