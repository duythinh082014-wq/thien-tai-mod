package com.naturaldisasters;

import com.naturaldisasters.command.DisasterCommand;
import com.naturaldisasters.disaster.DisasterManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NaturalDisastersMod implements ModInitializer {
    public static final String MOD_ID = "naturaldisasters";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[Natural Disasters] Đang khởi tạo mod Thiên Tai cho Fabric 1.20.1...");

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                DisasterCommand.register(dispatcher)
        );

        ServerTickEvents.END_SERVER_TICK.register(DisasterManager::tickServer);
    }
}
