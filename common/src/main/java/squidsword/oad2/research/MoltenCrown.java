package squidsword.oad2.research;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/** Empyrium's Signature upgrade, worn with an Empyrium helmet or better: lava's fog thins to a spectator's under a red wash, and falling blocks break on your head. */
public final class MoltenCrown {

    /** Vanilla's lava fog color at half opacity, so far-seeing lava doesn't look like air. */
    public static final int LAVA_TINT = 0x80991900;

    public static boolean sees(Entity entity) {
        return entity instanceof Player player && ResearchUpgrade.MOLTEN_CROWN.isActive(player);
    }

    /** A falling block touching a researched player drops as an item, like one that lands where it can't be placed. */
    public static boolean breaksOnHead(ServerLevel level, FallingBlockEntity falling, BlockState state) {
        if (level.getEntitiesOfClass(Player.class, falling.getBoundingBox(), MoltenCrown::sees).isEmpty()) {
            return false;
        }
        if (falling.dropItem && level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            falling.spawnAtLocation(level, state.getBlock());
        }
        falling.discard();
        return true;
    }
}
