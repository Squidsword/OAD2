package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import squidsword.oad2.research.Weightless;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import squidsword.oad2.bonus.Oad2Bonuses;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.research.Burrower;
import squidsword.oad2.research.Prune;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import squidsword.oad2.research.Salvage;
import squidsword.oad2.research.Siphon;
import squidsword.oad2.research.Symbiosis;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Siphon and Harvest: more experience. */
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int oad2$researchXp(int amount) {
        return Siphon.experience((Player) (Object) this, amount);
    }

    /** Burrower: crawling moves twice as fast. Vanilla caps the input at walking speed, so this scales the speed itself. */
    @ModifyReturnValue(method = "getSpeed", at = @At("RETURN"))
    private float oad2$burrower(float speed) {
        return Burrower.speed((Player) (Object) this, speed);
    }

    /** Salvage: the enchanting table's levels go on the item's record. Books carry it when they become enchanted books. */
    @Inject(method = "onEnchantmentPerformed", at = @At("HEAD"))
    private void oad2$recordEnchanting(ItemStack stack, int levels, CallbackInfo ci) {
        Salvage.record(stack, (Player) (Object) this, levels);
    }

    /** Reach research follows the inventory, so it's rechecked every second. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void oad2$refreshReach(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide() && player.tickCount % 20 == 0) {
            Oad2Bonuses.refreshReach(player);
        }
    }

    /** Symbiosis: pickaxe and shovel blocks are mined with the linked tool. NeoForge moves the body into getDigSpeed. */
    @ModifyExpressionValue(method = {"getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", "getDigSpeed"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F"))
    private float oad2$symbiosisSpeed(float speed, @Local(argsOnly = true) BlockState state) {
        ItemStack tool = Symbiosis.tool((Player) (Object) this, state);
        return tool == ((Player) (Object) this).getMainHandItem() ? speed : tool.getDestroySpeed(state);
    }

    /** Symbiosis: and harvested with it. NeoForge's harvest check starts from this method. */
    @ModifyExpressionValue(method = "hasCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelected()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack oad2$symbiosisTool(ItemStack held, @Local(argsOnly = true) BlockState state) {
        return Symbiosis.tool((Player) (Object) this, state);
    }

    /** Symbiosis: the linked tool's mining efficiency stands in for the held tool's. */
    @ModifyExpressionValue(method = {"getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", "getDigSpeed"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 0))
    private double oad2$symbiosisEfficiency(double efficiency, @Local(argsOnly = true) BlockState state) {
        return Symbiosis.efficiency((Player) (Object) this, state, efficiency);
    }

    /** Weightless: mining off the ground skips vanilla's 5x slowdown. NeoForge moves the body into getDigSpeed. */
    @ModifyExpressionValue(method = {"getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", "getDigSpeed"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean oad2$weightless(boolean onGround) {
        return Weightless.grounded((Player) (Object) this, onGround);
    }

    /** Prune: a researched axe mines what shears mine, as fast. */
    @ModifyExpressionValue(method = {"getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", "getDigSpeed"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F"))
    private float oad2$pruneSpeed(float speed, @Local(argsOnly = true) BlockState state) {
        return Prune.speed((Player) (Object) this, state, speed);
    }

    /** Prune: and harvests what they harvest, like cobwebs. */
    @ModifyExpressionValue(method = "hasCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean oad2$pruneHarvest(boolean correct, @Local(argsOnly = true) BlockState state) {
        return Prune.harvests((Player) (Object) this, state, correct);
    }

    /** Prune: mobs that ignore the axe get sheared by it. NeoForge shears from ShearsItem rather than each mob, so this sits upstream of both. */
    @WrapOperation(method = "interactOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult oad2$pruneShear(Entity entity, Player player, InteractionHand hand, Operation<InteractionResult> original) {
        InteractionResult result = original.call(entity, player, hand);
        return result.consumesAction() ? result : Prune.shear(player, entity, hand);
    }
}
