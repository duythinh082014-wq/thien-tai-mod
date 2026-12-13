package com.naturaldisasters.disaster;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class DisasterManager {
    private static final List<ActiveDisaster> ACTIVE = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static boolean autoEnabled = false;
    private static int autoCooldownTicks = 2400; // 2 phút

    public static void tickServer(MinecraftServer server) {
        Iterator<ActiveDisaster> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveDisaster d = it.next();
            if (d.tick()) {
                it.remove();
            }
        }

        if (autoEnabled && !server.getPlayerManager().getPlayerList().isEmpty()) {
            autoCooldownTicks--;
            if (autoCooldownTicks <= 0) {
                autoCooldownTicks = 2400 + RANDOM.nextInt(2400); // 2 - 4 phút
                List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
                ServerPlayerEntity target = players.get(RANDOM.nextInt(players.size()));
                DisasterType[] types = DisasterType.values();
                DisasterType chosen = types[RANDOM.nextInt(types.length)];

                double ox = (RANDOM.nextDouble() - 0.5) * 32.0;
                double oz = (RANDOM.nextDouble() - 0.5) * 32.0;
                Vec3d pos = target.getPos().add(ox, 0, oz);
                spawnDisaster(chosen, target.getServerWorld(), pos);

                server.getPlayerManager().broadcast(
                        Text.literal("⚠ CẢNH BÁO THIÊN TAI: " + chosen.getDisplayName() + " đang hình thành gần " + target.getName().getString() + "!")
                                .formatted(Formatting.RED, Formatting.BOLD),
                        false
                );
            }
        }
    }

    public static void spawnDisaster(DisasterType type, ServerWorld world, Vec3d pos) {
        ActiveDisaster disaster = switch (type) {
            case TORNADO -> new TornadoDisaster(world, pos);
            case METEOR -> new MeteorDisaster(world, pos);
            case EARTHQUAKE -> new EarthquakeDisaster(world, pos);
            case STORM -> new LightningStormDisaster(world, pos);
        };
        ACTIVE.add(disaster);
    }

    public static int stopAll() {
        int count = ACTIVE.size();
        ACTIVE.clear();
        return count;
    }

    public static int getActiveCount() {
        return ACTIVE.size();
    }

    public static boolean isAutoEnabled() {
        return autoEnabled;
    }

    public static void setAutoEnabled(boolean enabled) {
        autoEnabled = enabled;
    }
}
