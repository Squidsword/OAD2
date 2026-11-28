package squidsword.oad2.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.RoyalDraught;

@Mixin(ThrownSplashPotion.class)
public abstract class ThrownSplashPotionMixin {

    /** Royal Draught: marks a splash potion's effects. */
    @Inject(method = "onHitAsPotion", at = @At("HEAD"))
    private void oad2$splashing(ServerLevel level, ItemStack potionItem, HitResult hitResult, CallbackInfo ci) {
        RoyalDraught.applyingPotion(true);
    }

    @Inject(method = "onHitAsPotion", at = @At("RETURN"))
    private void oad2$splashed(ServerLevel level, ItemStack potionItem, HitResult hitResult, CallbackInfo ci) {
        RoyalDraught.applyingPotion(false);
    }
}
