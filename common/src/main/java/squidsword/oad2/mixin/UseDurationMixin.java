package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Marksman;

@Mixin(UseDuration.class)
public abstract class UseDurationMixin {

    @Shadow
    @Final
    private boolean remaining;

    /** Marksman: the bow model shows the head start, so it's already partly drawn. */
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private float oad2$marksmanPull(float duration, ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        LivingEntity entity = owner == null ? null : owner.asLivingEntity();
        if (remaining || entity == null || entity.getUseItem() != itemStack) {
            return duration;
        }
        return Marksman.timeHeld(entity, itemStack, (int) duration);
    }
}
