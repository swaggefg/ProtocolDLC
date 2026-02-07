package com.funtime.visuals.command;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.cosmetic.CosmeticManager;
import com.funtime.visuals.cosmetic.CosmeticType;
import com.funtime.visuals.gui.CosmeticMenu;
import com.funtime.visuals.registry.ModItems;
import com.funtime.visuals.registry.ModMenus;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

public class CosmeticCommand {

    private static final SuggestionProvider<ServerCommandSource> COSMETIC_TYPE_SUGGESTIONS = (context, builder) -> {
        return CommandSource.suggestMatching(
                Arrays.stream(CosmeticType.values()).map(CosmeticType::asString),
                builder
        );
    };

    private static final SuggestionProvider<ServerCommandSource> COSMETIC_ID_SUGGESTIONS = (context, builder) -> {
        String typeStr = StringArgumentType.getString(context, "type");
        CosmeticType type = CosmeticType.byName(typeStr);
        if (type != null) {
            CosmeticType finalType = type;
            return CommandSource.suggestMatching(
                    ModItems.COSMETIC_ITEMS.entrySet().stream()
                            .filter(e -> e.getValue().getType() == finalType)
                            .map(e -> e.getKey()),
                    builder
            );
        }
        return builder.buildFuture();
    };

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("cosmetic")
                .requires(source -> source.hasPermissionLevel(0))
                .then(CommandManager.literal("open")
                        .executes(CosmeticCommand::executeOpen))
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("type", StringArgumentType.word())
                                .suggests(COSMETIC_TYPE_SUGGESTIONS)
                                .then(CommandManager.argument("id", StringArgumentType.word())
                                        .suggests(COSMETIC_ID_SUGGESTIONS)
                                        .executes(CosmeticCommand::executeSet))
                                .executes(context -> {
                                    context.getSource().sendError(Text.translatable("command.funtime-visuals.cosmetic.set.usage"));
                                    return 0;
                                })))
                .then(CommandManager.literal("reset")
                        .executes(CosmeticCommand::executeResetAll)
                        .then(CommandManager.argument("type", StringArgumentType.word())
                                .suggests(COSMETIC_TYPE_SUGGESTIONS)
                                .executes(CosmeticCommand::executeReset)))
                .then(CommandManager.literal("list")
                        .executes(CosmeticCommand::executeList))
                .executes(context -> {
                    context.getSource().sendFeedback(() -> Text.translatable("command.funtime-visuals.cosmetic.usage"), false);
                    return 1;
                }));
    }

    private static int executeOpen(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        // Open the cosmetic GUI
        player.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, playerEntity) -> new CosmeticMenu(
                        syncId,
                        playerInventory,
                        new CosmeticMenu.CosmeticData(CosmeticType.HAT)
                ),
                Text.translatable("gui.funtime-visuals.cosmetic_title")
        ));

        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.cosmetic.open.success"), false);
        return 1;
    }

    private static int executeSet(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        String typeStr = StringArgumentType.getString(context, "type");
        String cosmeticId = StringArgumentType.getString(context, "id");

        CosmeticType type = CosmeticType.byName(typeStr);
        if (type == null) {
            source.sendError(Text.translatable("command.funtime-visuals.cosmetic.invalid_type", typeStr));
            return 0;
        }

        if (!ModItems.COSMETIC_ITEMS.containsKey(cosmeticId)) {
            source.sendError(Text.translatable("command.funtime-visuals.cosmetic.invalid_id", cosmeticId));
            return 0;
        }

        var cosmeticItem = ModItems.COSMETIC_ITEMS.get(cosmeticId);
        if (cosmeticItem.getType() != type) {
            source.sendError(Text.translatable("command.funtime-visuals.cosmetic.type_mismatch", cosmeticId, typeStr));
            return 0;
        }

        CosmeticManager.setCosmetic(player, type, cosmeticId);

        source.sendFeedback(() -> Text.translatable(
                "command.funtime-visuals.cosmetic.set.success",
                type.asString(),
                cosmeticId
        ), false);

        return 1;
    }

    private static int executeReset(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        String typeStr = StringArgumentType.getString(context, "type");
        CosmeticType type = CosmeticType.byName(typeStr);

        if (type == null) {
            source.sendError(Text.translatable("command.funtime-visuals.cosmetic.invalid_type", typeStr));
            return 0;
        }

        CosmeticManager.clearCosmetic(player, type);

        source.sendFeedback(() -> Text.translatable(
                "command.funtime-visuals.cosmetic.reset.success",
                type.asString()
        ), false);

        return 1;
    }

    private static int executeResetAll(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        CosmeticManager.clearAllCosmetics(player);

        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.cosmetic.resetall.success"), false);

        return 1;
    }

    private static int executeList(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();

        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.cosmetic.list.header"), false);

        for (CosmeticType type : CosmeticType.values()) {
            var cosmetics = ModItems.COSMETIC_ITEMS.entrySet().stream()
                    .filter(e -> e.getValue().getType() == type)
                    .map(e -> e.getKey())
                    .collect(Collectors.joining(", "));

            source.sendFeedback(() -> Text.translatable(
                    "command.funtime-visuals.cosmetic.list.type",
                    type.asString(),
                    cosmetics
            ), false);
        }

        return 1;
    }
}
