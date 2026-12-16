package squidsword.oad2.mixin;

import net.minecraft.world.damagesource.CombatRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import squidsword.oad2.config.Oad2Config;

@Mixin(CombatRules.class)
public abstract class CombatRulesMixin {

    /**
     * Raises vanilla's effective armor cap from 20 (80% reduction) to {@link Oad2Config#ARMOR_CAP}. Vanilla gear can't exceed 20 armor,
     * so this only matters for OAD2 armor, which climbs past it one point every other tier.
     */
    @ModifyConstant(method = "getDamageAfterAbsorb", constant = @Constant(floatValue = 20.0F))
    private static float oad2$raiseArmorCap(float vanillaCap) {
        return Oad2Config.ARMOR_CAP.get().floatValue();
    }
}
