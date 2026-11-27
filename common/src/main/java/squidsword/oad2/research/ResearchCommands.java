package squidsword.oad2.research;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import squidsword.oad2.platform.Services;

import java.util.Collection;
import java.util.List;

public final class ResearchCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("oad2")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("research")
                        .then(Commands.literal("reset")
                                .executes(context -> reset(context, List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> reset(context, EntityArgument.getPlayers(context, "targets")))))));
    }

    private static int reset(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players) throws CommandSyntaxException {
        for (ServerPlayer player : players) {
            Services.PLATFORM.setResearch(player, ResearchData.EMPTY);
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.oad2.research.reset", players.size()), true);
        return players.size();
    }
}
