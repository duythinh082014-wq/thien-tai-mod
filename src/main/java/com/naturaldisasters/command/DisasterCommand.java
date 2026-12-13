package com.naturaldisasters.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.naturaldisasters.disaster.DisasterManager;
import com.naturaldisasters.disaster.DisasterType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class DisasterCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("disaster")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("start")
                        .then(CommandManager.argument("type", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(
                                        List.of("tornado", "meteor", "earthquake", "storm"), builder))
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    return startDisaster(ctx.getSource(), StringArgumentType.getString(ctx, "type"), player);
                                })
                                .then(CommandManager.argument("target", EntityArgumentType.player())
                                        .executes(ctx -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                            return startDisaster(ctx.getSource(), StringArgumentType.getString(ctx, "type"), target);
                                        })
                                )
                        )
                )
                .then(CommandManager.literal("stop")
                        .executes(ctx -> {
                            int count = DisasterManager.stopAll();
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("[Thiên Tai] Đã dừng " + count + " thiên tai đang hoạt động.").formatted(Formatting.GREEN), true);
                            return count;
                        })
                )
                .then(CommandManager.literal("auto")
                        .then(CommandManager.literal("on")
                                .executes(ctx -> {
                                    DisasterManager.setAutoEnabled(true);
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("[Thiên Tai] Đã BẬT chế độ thiên tai ngẫu nhiên.").formatted(Formatting.YELLOW), true);
                                    return 1;
                                })
                        )
                        .then(CommandManager.literal("off")
                                .executes(ctx -> {
                                    DisasterManager.setAutoEnabled(false);
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("[Thiên Tai] Đã TẮT chế độ thiên tai ngẫu nhiên.").formatted(Formatting.GRAY), true);
                                    return 1;
                                })
                        )
                )
                .then(CommandManager.literal("status")
                        .executes(ctx -> {
                            String msg = String.format(
                                    "[Thiên Tai] Đang hoạt động: %d | Tự động: %s",
                                    DisasterManager.getActiveCount(),
                                    DisasterManager.isAutoEnabled() ? "BẬT" : "TẮT"
                            );
                            ctx.getSource().sendFeedback(() -> Text.literal(msg).formatted(Formatting.AQUA), false);
                            return 1;
                        })
                )
        );
    }

    private static int startDisaster(ServerCommandSource source, String rawType, ServerPlayerEntity target) {
        DisasterType type = DisasterType.fromString(rawType);
        if (type == null) {
            source.sendError(Text.literal("Loại thiên tai không hợp lệ! Hãy chọn: tornado, meteor, earthquake, storm."));
            return 0;
        }
        DisasterManager.spawnDisaster(type, target.getServerWorld(), target.getPos());
        source.sendFeedback(() -> Text.literal("[Thiên Tai] Đã triệu hồi " + type.getDisplayName() + " gần " + target.getName().getString() + "!")
                .formatted(Formatting.RED, Formatting.BOLD), true);
        return 1;
    }
}
