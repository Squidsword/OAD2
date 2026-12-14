package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Skyborne;

@Mixin(ElytraLayer.class)
public abstract class ElytraLayerMixin {

    /** Skyborne: a winged chestplate shows Elytra wings. Vanilla checks the item in render. */
    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"), require = 0)
    private boolean oad2$skyborne(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || Skyborne.isWinged(stack);
    }

    /** NeoForge moves that check into shouldRender. */
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), require = 0, remap = false)
    private boolean oad2$skyborneNeoForge(boolean render, ItemStack stack, LivingEntity entity) {
        return render || Skyborne.isWinged(stack);
    }
}
