package com.naturaldisasters.disaster;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.Random;

public class LightningStormDisaster extends ActiveDisaster {
    private static final Random RANDOM = new Random();

    public LightningStormDisaster(ServerWorld world, Vec3d center) {
        super(world, center, 240); // Kéo dài 12 giây
        world.setWeather(0, 400, true, true);
    }

    @Override
    protected void onTick() {
        if (age % 12 == 0) {
            double lx = center.x + (RANDOM.nextDouble() - 0.5) * 28.0;
            double lz = center.z + (RANDOM.nextDouble() - 0.5) * 28.0;
            int ly = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(lx), (int) Math.floor(lz));

            LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
            if (lightning != null) {
                lightning.refreshPositionAfterTeleport(lx, ly, lz);
                world.spawnEntity(lightning);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, lx, ly + 1.0, lz, 25, 0.8, 1.0, 0.8, 0.2);
            }
        }
    }
}
