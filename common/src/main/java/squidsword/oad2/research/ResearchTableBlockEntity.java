package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.registry.Oad2BlockEntities;

public class ResearchTableBlockEntity extends BlockEntity {

    public int time;
    public float open;
    public float oOpen;
    public float rot;
    public float oRot;
    private float tRot;

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(Oad2BlockEntities.RESEARCH_TABLE, pos, state);
    }

    public static void bookAnimationTick(Level level, BlockPos pos, BlockState state, ResearchTableBlockEntity entity) {
        entity.oOpen = entity.open;
        entity.oRot = entity.rot;
        Player player = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3.0, false);
        if (player != null) {
            entity.tRot = (float) Mth.atan2(player.getZ() - (pos.getZ() + 0.5), player.getX() - (pos.getX() + 0.5));
            entity.open += 0.05F;
        } else {
            entity.tRot += 0.01F;
            entity.open -= 0.05F;
        }
        entity.rot = rotLerpRad(0.2F, entity.rot, entity.tRot);
        entity.open = Mth.clamp(entity.open, 0.0F, 1.0F);
        entity.time++;
    }

    static float rotLerpRad(float delta, float from, float to) {
        float diff = to - from;
        while (diff >= (float) Math.PI) {
            diff -= (float) (Math.PI * 2);
        }
        while (diff < (float) -Math.PI) {
            diff += (float) (Math.PI * 2);
        }
        return from + delta * diff;
    }
}
