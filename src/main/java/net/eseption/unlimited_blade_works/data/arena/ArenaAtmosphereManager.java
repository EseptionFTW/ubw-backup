package net.eseption.unlimited_blade_works.data.arena;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;

public class ArenaAtmosphereManager {

    public static void applyAtmosphere(ServerLevel level, UBWType ubwType) {

        switch (ubwType) {
            case ARCHER -> {
                setTime(level, 12000);
                setWeather(level, false);
            }
            case SHIROU -> {
                setTime(level, 1000);
                setWeather(level, false);
            }
            case OATH_UNDER_SNOW -> {
                setTime(level, 18000);
                setWeather(level, true);
                level.getAllEntities().forEach(p -> {
                    level.sendParticles(
                            ParticleTypes.SNOWFLAKE,
                            p.getX(), p.getY() + 2, p.getZ(),
                            10,
                            5, 3, 5,
                            0.01
                    );
                });
            }

        }
    }

    public static void setTime(ServerLevel level, int time) {
        level.setDayTime(time);
    }

    public static void setWeather(ServerLevel level, boolean rain) {
        level.setWeatherParameters(
                0, //clear time
                6000,      //rain time
                rain,
                rain
        );

        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
                .set(false, level.getServer());
    }

}

