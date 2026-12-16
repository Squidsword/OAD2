package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Fletcher;

/** NeoForge's anvil asks ItemStack#supportsEnchantment where vanilla asks Enchantment#canEnchant, which FabricAnvilMenuMixin hooks. */
@Mixin(AnvilMenu.class)
public abstract class NeoForgeAnvilMenuMixin extends ItemCombinerMenu {

    private NeoForgeAnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
        super(menuType, containerId, inventory, access, slots);
    }

    /** Fletcher: Infinity goes on a crossbow. */
    @WrapOperation(method = "createResultInternal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;supportsEnchantment(Lnet/minecraft/core/Holder;)Z"))
    private boolean oad2$fletcher(ItemStack item, Holder<Enchantment> enchantment, Operation<Boolean> original) {
        return original.call(item, enchantment) || Fletcher.takesInfinity(player, item, enchantment.value());
    }
}
