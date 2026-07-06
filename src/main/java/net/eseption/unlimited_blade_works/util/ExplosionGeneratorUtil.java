package net.eseption.unlimited_blade_works.util;

import net.eseption.unlimited_blade_works.entity.explosion.ScalableExplosionEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ExplosionGeneratorUtil {

    public static void createExplosion(Level level, Player player, int maxRadius, float maxDamage) {
        ScalableExplosionEntity explosionEntity = new ScalableExplosionEntity(
                level,
                player,
                maxRadius,
                maxDamage
        );

        level.addFreshEntity(explosionEntity);
    }
}

/*

private boolean isExplanding = true;

 @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            BlockPos center = this.blockPosition();

            // 1. ACTIVE EXPANSION PHASE (BLOCK DELETION)
            if (isExpanding) {
                boolean canGrief = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);

                if (canGrief) {
                    int blockDestroyedThisTick = 0;



////////

                          if (blockDestroyedThisTick >= blocksPerTick) {
                                    break;
                                }
                            }
                        }
                    }
                }

    // Increment expansion radius every 2 ticks
                if (this.tickCount % 2 == 0) {
                    currentRadius++;
                }

                // Transition to lingering phase once full crater volume is achieved
                if (currentRadius > maxRadius) {
                    this.isExpanding = false;
                }
            }


            //aabb explosion damage



            // 3. LINGER MANAGEMENT & FINAL CLEANUP
            if (!isExpanding) {
                lingerTicks++;

                // Optional: Server-side lingering aesthetic particles (e.g., residual heat smoke)
                if (this.tickCount % 5 == 0) {
                    this.level().getServer().getLevel(this.level().dimension()).sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        this.getX(), this.getY(), this.getZ(),
                        10, 2.0, 2.0, 2.0, 0.05
                    );
                }

                // Completely remove the explosion entity once its aftermath lifespan concludes
                if (lingerTicks >= maxLingerDuration) {
                    this.discard();
                }
            }
        }
    }


*/