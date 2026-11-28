package squidsword.oad2.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.RoyalDraught;

@Mixin(PotionContents.class)
public abstract class PotionContentsMixin {

    /** Royal Draught: marks a drunk potion's effects. */
    @Inject(method = "applyToLivingEntity", at = @At("HEAD"))
    private void oad2$drinking(LivingEntity entity, float durationScale, CallbackInfo ci) {
        RoyalDraught.applyingPotion(true);
    }

    @Inject(method = "applyToLivingEntity", at = @At("RETURN"))
    private void oad2$drunk(LivingEntity entity, float durationScale, CallbackInfo ci) {
        RoyalDraught.applyingPotion(false);
    }
}
