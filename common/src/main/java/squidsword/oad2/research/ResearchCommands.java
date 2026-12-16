package squidsword.oad2.research;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Chat;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.veins.OreVeins;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import squidsword.oad2.config.ConfigEvents;
import squidsword.oad2.config.Oad2Config;

public final class ResearchCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("research").executes(ResearchCommands::open));
        dispatcher.register(Commands.literal("oad2")
                .executes(ResearchCommands::open)
                .then(Commands.literal("research")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reset")
                                .executes(context -> reset(context, List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> reset(context, EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("discover")
                                .then(Commands.argument("tier", StringArgumentType.word()).suggests(ResearchCommands::suggestTiers)
                                        .executes(context -> change(context, research -> research.discover(tier(context))))))
                        .then(Commands.literal("master")
                                .then(Commands.literal("all").executes(context -> change(context, ResearchCommands::masterAll)))
                                .then(Commands.argument("tier", StringArgumentType.word()).suggests(ResearchCommands::suggestTiers)
                                        .executes(context -> change(context, research -> research.discover(tier(context)).withMaxedUpgrades(tier(context))))))
                        .then(Commands.literal("mined")
                                .then(Commands.argument("tier", StringArgumentType.word()).suggests(ResearchCommands::suggestTiers)
                                        .then(Commands.argument("count", IntegerArgumentType.integer(0))
                                                .executes(context -> change(context, research -> research.withMined(tier(context),
                                                        IntegerArgumentType.getInteger(context, "count"))))))))
                .then(Commands.literal("veins")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            context.getSource().sendSuccess(() -> Oad2Chat.message(Component.literal(OreVeins.describe(player))), false);
                            return 1;
                        }))
                .then(Commands.literal("config")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reload").executes(ResearchCommands::reloadConfig))));
    }

    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        if (!ConfigEvents.reload()) {
            context.getSource().sendFailure(Oad2Chat.message(Component.translatable("commands.oad2.config.invalid")));
            return 0;
        }
        context.getSource().sendSuccess(() -> Oad2Chat.message(Component.translatable("commands.oad2.config.reloaded")), true);
        return 1;
    }

    /** Opens the Research Table anywhere, once the player has earned it, already has research, or is in creative. */
    private static int open(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        AdvancementHolder unlock = context.getSource().getServer().getAdvancements().get(Constants.id("research_table"));
        boolean earned = unlock != null && player.getAdvancements().getOrStartProgress(unlock).isDone();
        if (!earned && !player.hasInfiniteMaterials() && !Services.PLATFORM.getResearch(player).hasProgress()) {
            context.getSource().sendFailure(Oad2Chat.message(Component.translatable("commands.oad2.research.locked")));
            return 0;
        }
        player.openMenu(ResearchTableMenu.portable(player));
        return 1;
    }

    private static Oad2Tier tier(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String id = StringArgumentType.getString(context, "tier");
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (tier.id().equals(id)) {
                return tier;
            }
        }
        throw new SimpleCommandExceptionType(Oad2Chat.message(Component.literal("Unknown tier: " + id))).create();
    }

    private static CompletableFuture<Suggestions> suggestTiers(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(Arrays.stream(Oad2Tier.values()).map(Oad2Tier::id), builder);
    }

    private interface Change {
        ResearchData apply(ResearchData research) throws CommandSyntaxException;
    }

    private static int change(CommandContext<CommandSourceStack> context, Change change) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResearchData research = change.apply(Services.PLATFORM.getResearch(player));
        Services.PLATFORM.setResearch(player, research);
        Retired.check(player, research);
        Oad2Bonuses.refresh(player);
        context.getSource().sendSuccess(() -> Oad2Chat.message(Component.literal("Updated research for " + player.getScoreboardName())), true);
        return 1;
    }

    private static ResearchData masterAll(ResearchData research) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            research = research.discover(tier).withMaxedUpgrades(tier).withMined(tier, Oad2Config.MINED_CAP.get());
        }
        return research;
    }

    private static int reset(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players) throws CommandSyntaxException {
        for (ServerPlayer player : players) {
            Services.PLATFORM.setResearch(player, ResearchData.EMPTY);
            Oad2Bonuses.refresh(player);
        }
        context.getSource().sendSuccess(() -> Oad2Chat.message(Component.translatable("commands.oad2.research.reset", players.size())), true);
        return players.size();
    }
}
