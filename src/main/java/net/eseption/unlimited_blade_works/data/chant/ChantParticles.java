package net.eseption.unlimited_blade_works.data.chant;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

public class ChantParticles {

    private static final Vector3f UBW_BLUE = new Vector3f(0.35F, 0.60F, 1.00F);
    private static float rotation = 0f;

    public static void spawnChantAura(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        rotation = 0.08f;

        for (int ring = 0; ring < 3; ring++) {

            double radius = 0.5 + (ring *0.5);

            for (int i = 0; i < 20; i++) {
                double angle = rotation * (1 + ring * 0.15)
                        + (Math.PI * 2 * i / 20);

                double x = player.getX() + Math.cos(angle) * radius;
                double y = player.getY() + 0.05 + ring * 0.08;
                double z = player.getZ() + Math.sin(angle) * radius;

                //blue floor particles
                serverLevel.sendParticles(new DustParticleOptions(UBW_BLUE, 1.3F), x, y + 0.1, z, 1, 0, 0.01, 0, 0);

                //taller blue floor particles
                serverLevel.sendParticles(new DustParticleOptions(UBW_BLUE, 1.3F), x, y + 0.3, z, 1, 0, 0, 0, 0);

                //sparks
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 1, 0, 0.01, 0, 0);

                //dark ash
                serverLevel.sendParticles(ParticleTypes.ASH, x, y + 0.5, z, 1, 0, 1, 0, 0);

                //heavy smoke
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0, -0.02, 0, 0);
            }

        }
    }

    /*public static void chantAura2(Player player) {
        ClientLevel level = Minecraft.getInstance().level;
        //if (level == null) return;

        rotation += 0.08F;

        for (int ring = 0; ring < 3; ring++) {

            double radius = 0.5 + (ring*0.5);

            for (int i = 0; i < 20; i++) {

                //double angle = rotation + (Math.PI * 2 * i / 20);
                double angle = rotation * (1 + ring * 0.15)
                        + (Math.PI * 2 * i / 20);

                double x = player.getX() + Math.cos(angle) * radius;
                double z = player.getZ() + Math.sin(angle) * radius;

                // Keeps the mist low to the ground
                double y = player.getY() + 0.05 + ring * 0.08;

                //blue floor particles
                level.addParticle(
                        new DustParticleOptions(UBW_BLUE, 1.3F),
                        x,
                        y + 0.1,
                        z,
                        0,
                        0.01,
                        0
                );


                //taller blue particles
                level.addParticle(
                        new DustParticleOptions(UBW_BLUE, 1.3F),
                        x,
                        y + 0.3,
                        z,
                        0,
                        0,
                        0
                );

                //sparks
                level.addParticle(
                        ParticleTypes.ELECTRIC_SPARK,
                        x,
                        y,
                        z,
                        0,
                        0.01,
                        0
                );

                //Dark ash
                level.addParticle(
                        ParticleTypes.ASH,
                        x ,
                        y + 0.5,
                        z ,
                        0,
                        1,
                        0
                );

                //Big Smoke
                level.addParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x,
                        y,
                        z,
                        0,
                        -0.02,
                        0
                );
            }
        }
    }*/

    public static void magicParticlesSummon(Player player) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource random = level.random;

        for (int i = 0; i < 50; i++) {

            double angle = random.nextDouble() * Math.PI * 2.0;

            double speed = 0.8 + random.nextDouble() * 0.25;
                level.addParticle(
                        new DustParticleOptions(UBW_BLUE, 1.8F),
                        player.getX(),
                        player.getY() + 0.85,
                        player.getZ(),
                        Math.cos(angle) * speed,
                        random.nextDouble() * 2.0,
                        Math.sin(angle) * speed
                );

                //
                level.addParticle(
                        new DustParticleOptions(UBW_BLUE, 1.8F),
                        player.getX(),
                        player.getY()+1,
                        player.getZ(),
                        Math.cos(angle) * speed*speed,
                        random.nextDouble() * 2.0,
                        Math.sin(angle) * speed*speed
                );

                /*//fast shooting sparks (too impactful
                level.addParticle(
                        ParticleTypes.ELECTRIC_SPARK,
                        player.getX(),
                        player.getY() + 0.25,
                        player.getZ(),
                        Math.cos(angle) * speed/2,
                        random.nextDouble(),
                        Math.sin(angle) * speed/2
                );*/

        }
    }

    public static void chantFinish(ServerPlayer player) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource random = level.random;

        for (int i = 0; i < 500; i++) {

            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = random.nextDouble() * 15.0;

            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;

            level.addParticle(
                    new DustParticleOptions(UBW_BLUE, 2.0F),
                    x,
                    player.getY() + random.nextDouble(),
                    z,
                    0,
                    0.02,
                    0
            );
        }
    }

    public static void chantExplosion(ServerPlayer player) {

    }
}