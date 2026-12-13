package com.naturaldisasters.disaster;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.List;
import java.util.Random;

public class EarthquakeDisaster extends ActiveDisaster {
    private static final Random RANDOM = new Random();

    public EarthquakeDisaster(ServerWorld world, Vec3d center) {
        super(world, center, 200); // Kéo dài 10 giây
    }

    @Override
    protected void onTick() {
        // Rung lắc thực thể trên mặt đất
        if (age % 3 == 0) {
            Box box = new Box(center.x - 20, center.y - 10, center.z - 20, center.x + 20, center.y + 15, center.z + 20);
            List<Entity> entities = world.getEntitiesByClass(Entity.class, box, Entity::isOnGround);
            for (Entity e : entities) {
                e.addVelocity((RANDOM.nextDouble() - 0.5) * 0.35, 0.14, (RANDOM.nextDouble() - 0.5) * 0.35);
                e.velocityModified = true;
            }
        }

        // Âm thanh gầm rú lòng đất
        if (age % 12 == 0) {
            world.playSound(null, BlockPos.ofFloored(center), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.AMBIENT, 1.2f, 0.4f);
        }

        // Tạo vết nứt sụt lún và hạt đất đá văng lên
        if (age % 2 == 0) {
            int bx = (int) Math.floor(center.x + (RANDOM.nextDouble() - 0.5) * 28);
            int bz = (int) Math.floor(center.z + (RANDOM.nextDouble() - 0.5) * 28);
            int by = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            BlockPos pos = new BlockPos(bx, by, bz);
            BlockState state = world.getBlockState(pos);

            if (!state.isAir() && !state.isOf(Blocks.BEDROCK) && !state.hasBlockEntity()
                    && state.getHardness(world, pos) >= 0 && state.getHardness(world, pos) <= 3.0f) {
                world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
                        bx + 0.5, by + 1.0, bz + 0.5, 10, 0.4, 0.3, 0.4, 0.1);
                if (RANDOM.nextInt(3) == 0) {
                    FallingBlockEntity falling = FallingBlockEntity.spawnFromBlock(world, pos, state);
                    if (falling != null) {
                        falling.setVelocity(0, 0.25, 0);
                        falling.velocityModified = true;
                    }
                }
            }
        }
    }
}
