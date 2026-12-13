package com.naturaldisasters.disaster;

import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MeteorDisaster extends ActiveDisaster {
    private static final Random RANDOM = new Random();
    private final List<MeteorProjectile> meteors = new ArrayList<>();

    public MeteorDisaster(ServerWorld world, Vec3d center) {
        super(world, center, 240); // Mưa thiên thạch trong 12 giây
    }

    @Override
    protected void onTick() {
        // Cứ mỗi 25 ticks phóng 1 thiên thạch mới từ trên trời xuống
        if (age % 25 == 1) {
            double tx = center.x + (RANDOM.nextDouble() - 0.5) * 24.0;
            double tz = center.z + (RANDOM.nextDouble() - 0.5) * 24.0;
            int groundY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(tx), (int) Math.floor(tz));
            Vec3d start = new Vec3d(tx + 18, groundY + 45, tz - 12);
            Vec3d target = new Vec3d(tx, groundY, tz);
            Vec3d vel = target.subtract(start).normalize().multiply(1.4);
            meteors.add(new MeteorProjectile(start, vel, groundY));
        }

        Iterator<MeteorProjectile> it = meteors.iterator();
        while (it.hasNext()) {
            MeteorProjectile m = it.next();
            m.pos = m.pos.add(m.vel);

            // Vệt lửa & khói thiên thạch
            world.spawnParticles(ParticleTypes.FLAME, m.pos.x, m.pos.y, m.pos.z, 12, 0.5, 0.5, 0.5, 0.05);
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, m.pos.x, m.pos.y, m.pos.z, 8, 0.4, 0.4, 0.4, 0.02);
            world.spawnParticles(ParticleTypes.LAVA, m.pos.x, m.pos.y, m.pos.z, 4, 0.3, 0.3, 0.3, 0.02);

            BlockPos checkPos = BlockPos.ofFloored(m.pos);
            if (!world.getBlockState(checkPos).isAir() || m.pos.y <= m.targetY) {
                impact(m.pos);
                it.remove();
            }
        }
    }

    private void impact(Vec3d pos) {
        world.createExplosion(null, pos.x, pos.y, pos.z, 4.5f, true, World.ExplosionSourceType.TNT);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y, pos.z, 2, 0.5, 0.5, 0.5, 0);
        world.playSound(null, BlockPos.ofFloored(pos), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.WEATHER, 2.5f, 0.6f);

        // Để lại vài khối Magma & Obsidian trong hố thiên thạch
        BlockPos base = BlockPos.ofFloored(pos);
        for (int i = 0; i < 6; i++) {
            BlockPos p = base.add(RANDOM.nextInt(5) - 2, -1, RANDOM.nextInt(5) - 2);
            if (!world.getBlockState(p).isOf(Blocks.BEDROCK)) {
                world.setBlockState(p, RANDOM.nextBoolean() ? Blocks.MAGMA_BLOCK.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
            }
        }
    }

    private static class MeteorProjectile {
        Vec3d pos;
        final Vec3d vel;
        final int targetY;

        MeteorProjectile(Vec3d pos, Vec3d vel, int targetY) {
            this.pos = pos;
            this.vel = vel;
            this.targetY = targetY;
        }
    }
}
