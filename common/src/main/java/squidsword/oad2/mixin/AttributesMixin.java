package squidsword.oad2.mixin;

import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Attributes.class)
public abstract class AttributesMixin {

    /** Lifts vanilla's toughness cap of 20, which full Empyrium and Eternium already reach before research or infusion, and its reach cap of 64, which late Excavation and Combat pass. */
    @ModifyArgs(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/RangedAttribute;<init>(Ljava/lang/String;DDD)V"))
    private static void oad2$raiseCaps(Args args) {
        switch ((String) args.get(0)) {
            case "attribute.name.generic.armor_toughness" -> args.set(3, 1024.0);
            case "attribute.name.player.block_interaction_range", "attribute.name.player.entity_interaction_range" -> args.set(3, 256.0);
            default -> {
            }
        }
    }
}
