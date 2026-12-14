package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.apache.commons.lang3.function.TriConsumer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad1Import;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.tooltip.Oad2Tooltips;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.Gourmand;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    private static final ThreadLocal<Player> OAD2$VIEWER = new ThreadLocal<>();

    @WrapMethod(method = "getTooltipLines")
    private List<Component> oad2$rememberViewer(Item.TooltipContext context, @Nullable Player player, TooltipFlag flag, Operation<List<Component>> original) {
        OAD2$VIEWER.set(player);
        try {
            return original.call(context, player, flag);
        } finally {
            OAD2$VIEWER.remove();
        }
    }

    /**
     * Only tooltips read modifiers by slot group, so research bonuses fold into the item's own attribute lines here. Enchantment modifiers are
     * read after this call, so they keep their vanilla lines, and research-only lines follow them.
     */
    @WrapOperation(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/ItemAttributeModifiers;forEach(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V"))
    private void oad2$foldBonuses(ItemAttributeModifiers modifiers, EquipmentSlotGroup group,
                                  TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer, Operation<Void> original,
                                  @Share("remaining") LocalRef<Map<Holder<Attribute>, Double>> remainingRef) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!Oad2Items.TIERS.containsKey(stack.getItem()) || group != EquipmentSlotGroup.bySlot(Oad2Bonuses.slotFor(stack))) {
            original.call(modifiers, group, consumer);
            return;
        }
        Map<Holder<Attribute>, Double> remaining = Oad2Bonuses.itemBonuses(OAD2$VIEWER.get(), stack);
        remaining.remove(Attributes.STEP_HEIGHT);
        remainingRef.set(remaining);
        original.call(modifiers, group, (TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display>) (attribute, modifier, display) -> {
            Double extra = modifier.operation() == AttributeModifier.Operation.ADD_VALUE ? remaining.remove(attribute) : null;
            consumer.accept(attribute, extra == null ? modifier : new AttributeModifier(modifier.id(), modifier.amount() + extra, modifier.operation()),
                    attribute.is(Attributes.MINING_EFFICIENCY) ? Oad2Tooltips.researched(display) : display);
        });
    }

    @WrapOperation(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;forEachModifier(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"))
    private void oad2$researchAfterEnchantments(ItemStack stack, EquipmentSlotGroup group, BiConsumer<Holder<Attribute>, AttributeModifier> enchantments,
                                                Operation<Void> original, @Local(argsOnly = true) TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer,
                                                @Share("remaining") LocalRef<Map<Holder<Attribute>, Double>> remainingRef) {
        original.call(stack, group, enchantments);
        if (remainingRef.get() != null) {
            remainingRef.get().forEach((attribute, amount) -> consumer.accept(attribute,
                    new AttributeModifier(Constants.id("bonus"), amount, AttributeModifier.Operation.ADD_VALUE),
                    Oad2Tooltips.researched(ItemAttributeModifiers.Display.attributeModifiers())));
        }
    }

    /** OAD1 import: Unbreakable comes off OAD2 items a player carries. */
    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void oad2$stripUnbreakable(Level level, Entity owner, @Nullable EquipmentSlot slot, CallbackInfo ci) {
        Oad1Import.stripUnbreakable((ItemStack) (Object) this);
    }

    /** Gourmand: chewing particles and sounds keep pace with the shorter meal. */
    @ModifyExpressionValue(method = "onUseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/Consumable;shouldEmitParticlesAndSounds(I)Z"))
    private boolean oad2$gourmandEffects(boolean emits, @Local Consumable consumable, @Local(argsOnly = true) LivingEntity user, @Local(argsOnly = true) int remaining) {
        return Gourmand.hastens(user) ? Gourmand.emitsEffects(consumable, remaining) : emits;
    }
}
