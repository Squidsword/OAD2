package squidsword.oad2.mixin;

import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Attributes.class)
public abstract class AttributesMixin {

    /** Lifts vanilla's toughness cap of 20, which full Empyrium and Eternium already reach before research or infusion. */
    @ModifyArgs(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/RangedAttribute;<init>(Ljava/lang/String;DDD)V"))
    private static void oad2$raiseToughnessCap(Args args) {
        if ("attribute.name.generic.armor_toughness".equals(args.get(0))) {
            args.set(3, 1024.0);
        }
    }
}
