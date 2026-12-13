package com.naturaldisasters.disaster;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public abstract class ActiveDisaster {
    protected final ServerWorld world;
    protected Vec3d center;
    protected int age = 0;
    protected final int maxAge;

    public ActiveDisaster(ServerWorld world, Vec3d center, int maxAge) {
        this.world = world;
        this.center = center;
        this.maxAge = maxAge;
    }

    public boolean tick() {
        age++;
        onTick();
        return age >= maxAge;
    }

    protected abstract void onTick();
}
