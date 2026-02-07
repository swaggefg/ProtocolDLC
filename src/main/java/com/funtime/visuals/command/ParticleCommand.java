package com.funtime.visuals.command;

import com.funtime.visuals.cosmetic.CosmeticManager;
import com.funtime.visuals.registry.ModParticles;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

public class ParticleCommand {

    private static final List<String> PARTICLE_EFFECTS = Arrays.asList(
            "flame", "hearts", "note", "magic", "snow", "ender", "none"
    );

    private static final SuggestionProvider<ServerCommandSource> PARTICLE_SUGGESTIONS = (context, builder) -> {
        return CommandSource.suggestMatching(PARTICLE_EFFECTS, builder);
    };

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("particle")
                .requires(source -> source.hasPermissionLevel(0))
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("effect", StringArgumentType.word())
                                .suggests(PARTICLE_SUGGESTIONS)
                                .executes(ParticleCommand::executeSet)))
                .then(CommandManager.literal("clear")
                        .executes(ParticleCommand::executeClear))
                .then(CommandManager.literal("list")
                        .executes(ParticleCommand::executeList))
                .executes(context -> {
                    context.getSource().sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.usage"), false);
                    return 1;
                }));
    }

    private static int executeSet(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        String effect = StringArgumentType.getString(context, "effect");

        if (!PARTICLE_EFFECTS.contains(effect)) {
            source.sendError(Text.translatable("command.funtime-visuals.particle.invalid_effect", effect));
            return 0;
        }

        if (effect.equals("none")) {
            CosmeticManager.setParticle(player, "");
            source.sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.clear.success"), false);
        } else {
            CosmeticManager.setParticle(player, effect);
            source.sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.set.success", effect), false);
        }

        return 1;
    }

    private static int executeClear(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        CosmeticManager.setParticle(player, "");

        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.clear.success"), false);

        return 1;
    }

    private static int executeList(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();

        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.list.header"), false);

        String effects = String.join(", ", PARTICLE_EFFECTS);
        source.sendFeedback(() -> Text.translatable("command.funtime-visuals.particle.list.effects", effects), false);

        return 1;
    }
}
