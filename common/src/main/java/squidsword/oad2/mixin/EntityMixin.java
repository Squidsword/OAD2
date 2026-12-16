package squidsword.oad2.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.MoltenEdge;
import squidsword.oad2.config.Oad2Config;

@Mixin(Entity.class)
public abstract class EntityMixin implements MoltenEdge.Burning {

    @Unique
    private boolean oad2$moltenBurning;

    @Override
    public boolean oad2$isMoltenBurning() {
        return oad2$moltenBurning;
    }

    @Override
    public void oad2$setMoltenBurning(boolean burning) {
        oad2$moltenBurning = burning;
    }

    /** Molten Edge: a fire it lit deals its damage more often. */
    @ModifyConstant(method = "baseTick", constant = @Constant(intValue = 20))
    private int oad2$moltenBurnInterval(int interval) {
        return oad2$moltenBurning ? Oad2Config.MOLTEN_EDGE_BURN_INTERVAL.get() : interval;
    }

    @Inject(method = "setRemainingFireTicks", at = @At("HEAD"))
    private void oad2$fireOut(int remainingTicks, CallbackInfo ci) {
        if (remainingTicks <= 0) {
            oad2$moltenBurning = false;
        }
    }
}
