package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;

/** An OAD2 ore. Only players who have discovered its tier can mine it, so a borrowed pickaxe isn't enough. */
public class Oad2OreBlock extends DropExperienceBlock {

    private final Oad2Tier tier;

    public Oad2OreBlock(Oad2Tier tier, IntProvider experience, Properties properties) {
        super(experience, properties.pushReaction(PushReaction.BLOCK));
        this.tier = tier;
    }

    public Oad2Tier tier() {
        return tier;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (Services.PLATFORM.getResearch(player).isDiscovered(tier)) {
            return super.getDestroyProgress(state, player, level, pos);
        }
        if (!player.level().isClientSide()) {
            player.displayClientMessage(Component.translatable("research.oad2.undiscovered_ore",
                    Component.translatable(getDescriptionId())), true);
        }
        return 0;
    }
}
