package squidsword.oad2.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import squidsword.oad2.research.Plunder;
import squidsword.oad2.research.Prospector;
import squidsword.oad2.research.Salvage;
import squidsword.oad2.registry.Oad2Components;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Blacksmith;
import squidsword.oad2.research.Bowyer;
import squidsword.oad2.research.Everdraw;
import squidsword.oad2.research.Limitless;
import squidsword.oad2.research.Skyborne;
import squidsword.oad2.config.Oad2Config;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    @Shadow
    private int repairItemCountCost;
    @Shadow
    @Final
    private DataSlot cost;

    private AnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
        super(menuType, containerId, inventory, access, slots);
    }

    /** Limitless: the "Too Expensive!" cap of 40 levels lifts. NeoForge moves the body into createResultInternal. */
    @ModifyConstant(method = {"createResult", "createResultInternal"}, constant = @Constant(intValue = 40, ordinal = 2))
    private int oad2$limitless(int cap) {
        return Limitless.uncapped(player) ? Integer.MAX_VALUE : cap;
    }

    /** Skyborne: an Elytra combines into the chestplate. Hooked after the body's first line, so NeoForge's createResult wrapper still fires its event. */
    @Inject(method = {"createResult", "createResultInternal"}, cancellable = true,
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/AnvilMenu;onlyRenaming:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void oad2$skyborne(CallbackInfo ci) {
        ItemStack chestplate = inputSlots.getItem(0);
        ItemStack elytra = inputSlots.getItem(1);
        ItemStack result = Skyborne.combine(player, chestplate, elytra);
        if (result.isEmpty()) {
            return;
        }
        int priorWork = Math.max(chestplate.getOrDefault(DataComponents.REPAIR_COST, 0), elytra.getOrDefault(DataComponents.REPAIR_COST, 0));
        int price = Oad2Config.SKYBORNE_ANVIL_COST.get() + chestplate.getOrDefault(DataComponents.REPAIR_COST, 0) + elytra.getOrDefault(DataComponents.REPAIR_COST, 0);
        result.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(priorWork));
        boolean tooExpensive = price >= 40 && !player.hasInfiniteMaterials() && !Limitless.uncapped(player);
        repairItemCountCost = 0;
        cost.set(price);
        resultSlots.setItem(0, tooExpensive ? ItemStack.EMPTY : result);
        broadcastChanges();
        ci.cancel();
    }

    /** Salvage: the result carries both inputs' records plus the levels it costs. */
    @ModifyArg(method = {"createResult", "createResultInternal"}, index = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private ItemStack oad2$recordAnvil(ItemStack result) {
        if (!result.isEmpty() && !player.hasInfiniteMaterials()) {
            result.set(Oad2Components.EXPERIENCE_SPENT, Salvage.spent(inputSlots.getItem(0)) + Salvage.spent(inputSlots.getItem(1)));
            Salvage.record(result, player, cost.get());
        }
        return result;
    }

    /** Prospector and Plunder: Fortune and Looting can combine past III, and a level IV book keeps its level. */
    @WrapOperation(method = {"createResult", "createResultInternal"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"))
    private int oad2$prospector(Enchantment enchantment, Operation<Integer> original) {
        int max = Prospector.maxLevel(player, inputSlots.getItem(0), inputSlots.getItem(1), enchantment, original.call(enchantment));
        return Plunder.maxLevel(player, inputSlots.getItem(0), inputSlots.getItem(1), enchantment, max);
    }

    /** Bowyer: string repairs a bow or crossbow. */
    @WrapOperation(method = {"createResult", "createResultInternal"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isValidRepairItem(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean oad2$bowyer(ItemStack item, ItemStack material, Operation<Boolean> original) {
        return original.call(item, material) || Bowyer.repairs(player, item, material);
    }

    /** Blacksmith: anvil work that leaves the enchantments as they were keeps the prior work cost instead of doubling it. */
    @WrapOperation(method = {"createResult", "createResultInternal"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/AnvilMenu;calculateIncreasedRepairCost(I)I"))
    private int oad2$blacksmith(int baseCost, Operation<Integer> original, @Local ItemEnchantments.Mutable enchantments) {
        boolean unchanged = enchantments.toImmutable().equals(EnchantmentHelper.getEnchantmentsForCrafting(inputSlots.getItem(0)));
        return unchanged && Blacksmith.keepsWorkCost(player) ? baseCost : original.call(baseCost);
    }

    /** Everdraw: Infinity and Mending combine on a bow. */
    @WrapOperation(method = {"createResult", "createResultInternal"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/Enchantment;areCompatible(Lnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;)Z"))
    private boolean oad2$everdraw(Holder<Enchantment> enchantment, Holder<Enchantment> other, Operation<Boolean> original) {
        return original.call(enchantment, other) || Everdraw.combines(player, inputSlots.getItem(0), enchantment, other);
    }
}
