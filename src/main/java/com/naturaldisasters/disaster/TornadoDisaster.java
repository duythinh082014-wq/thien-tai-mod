package com.naturaldisasters.disaster;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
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

public class TornadoDisaster extends ActiveDisaster {
    private static final Random RANDOM = new Random();
    private double dirX;
    private double dirZ;

    public TornadoDisaster(ServerWorld world, Vec3d center) {
        super(world, center, 400); // Kéo dài 20 giây
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        this.dirX = Math.cos(angle) * 0.16;
        this.dirZ = Math.sin(angle) * 0.16;
    }

    @Override
    protected void onTick() {
        // Di chuyển tâm lốc xoáy từ từ và đổi hướng nhẹ
        if (age % 40 == 0) {
            dirX += (RANDOM.nextDouble() - 0.5) * 0.08;
            dirZ += (RANDOM.nextDouble() - 0.5) * 0.08;
        }
        double nextX = center.x + dirX;
        double nextZ = center.z + dirZ;
        int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(nextX), (int) Math.floor(nextZ));
        center = new Vec3d(nextX, topY, nextZ);

        // Hiệu ứng xoắn ốc hình phễu cao 24 block
        for (int h = 0; h < 24; h += 2) {
            double radius = 1.2 + (h * 0.28);
            double theta = (age * 0.45) + (h * 0.55);
            double px = center.x + Math.cos(theta) * radius;
            double pz = center.z + Math.sin(theta) * radius;
            world.spawnParticles(ParticleTypes.CLOUD, px, center.y + h, pz, 2, 0.25, 0.25, 0.25, 0.02);
            if (h % 4 == 0) {
                world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, center.y + h, pz, 1, 0.2, 0.2, 0.2, 0.01);
            }
        }

        // Âm thanh gió gào
        if (age % 15 == 0) {
            world.playSound(null, BlockPos.ofFloored(center), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.WEATHER, 1.8f, 0.6f);
        }

        // Cuốn bay thực thể trong bán kính 12 block
        Box box = new Box(center.x - 12, center.y - 4, center.z - 12, center.x + 12, center.y + 26, center.z + 12);
        List<Entity> entities = world.getEntitiesByClass(Entity.class, box, e -> true);
        for (Entity entity : entities) {
            double dx = center.x - entity.getX();
            double dz = center.z - entity.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 12.0 && dist > 0.1) {
                // Lực hút vào tâm + lực xoay tiếp tuyến + lực nâng lên trời
                double pull = 0.09;
                double tangent = 0.16;
                double vx = (dx / dist) * pull - (dz / dist) * tangent;
                double vz = (dz / dist) * pull + (dx / dist) * tangent;
                double vy = dist < 4.5 ? 0.22 : 0.08;
                entity.addVelocity(vx, vy, vz);
                entity.velocityModified = true;
            }
        }

        // Bốc ngẫu nhiên khối đất/lá/cát nhẹ lên không trung
        if (age % 4 == 0) {
            int bx = (int) Math.floor(center.x + (RANDOM.nextDouble() - 0.5) * 10);
            int bz = (int) Math.floor(center.z + (RANDOM.nextDouble() - 0.5) * 10);
            int by = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            BlockPos pos = new BlockPos(bx, by, bz);
            BlockState state = world.getBlockState(pos);
            if (!state.isAir() && state.getHardness(world, pos) >= 0 && state.getHardness(world, pos) <= 2.5f
                    && !state.isOf(Blocks.BEDROCK) && !state.hasBlockEntity()) {
                FallingBlockEntity falling = FallingBlockEntity.spawnFromBlock(world, pos, state);
                if (falling != null) {
                    falling.setVelocity((RANDOM.nextDouble() - 0.5) * 0.6, 0.9, (RANDOM.nextDouble() - 0.5) * 0.6);
                    falling.velocityModified = true;
                }
            }
        }
    }
}
