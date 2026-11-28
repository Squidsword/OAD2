package squidsword.oad2.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Foresight;

import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin extends AbstractContainerMenu implements Foresight.Clues {

    @Shadow
    @Final
    private Container enchantSlots;
    @Shadow
    @Final
    private ContainerLevelAccess access;
    @Shadow
    @Final
    public int[] costs;
    @Shadow
    @Final
    public int[] enchantClue;

    @Unique
    private final int[] oad2$secondClue = {-1, -1, -1};
    @Unique
    private final int[] oad2$secondLevel = {-1, -1, -1};
    @Unique
    private Player oad2$player;

    private EnchantmentMenuMixin(@Nullable MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow
    protected abstract List<EnchantmentInstance> getEnchantmentList(RegistryAccess access, ItemStack itemStack, int slot, int enchantmentCost);

    @Override
    public int oad2$secondClue(int option) {
        return oad2$secondClue[option];
    }

    @Override
    public int oad2$secondLevel(int option) {
        return oad2$secondLevel[option];
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void oad2$addClueSlots(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        oad2$player = inventory.player;
        for (int i = 0; i < 3; i++) {
            addDataSlot(DataSlot.shared(oad2$secondClue, i));
            addDataSlot(DataSlot.shared(oad2$secondLevel, i));
        }
    }

    /** Foresight: alongside vanilla's clue, find the next enchantment each option would give. Recomputing the list doesn't disturb vanilla's rolls. */
    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void oad2$foresight(Container container, CallbackInfo ci) {
        if (container != enchantSlots) {
            return;
        }
        ItemStack item = container.getItem(0);
        access.execute((level, pos) -> {
            var holders = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
            for (int option = 0; option < 3; option++) {
                oad2$secondClue[option] = -1;
                oad2$secondLevel[option] = -1;
                if (costs[option] <= 0 || item.isEmpty() || !Foresight.reveals(oad2$player, item)) {
                    continue;
                }
                for (EnchantmentInstance instance : getEnchantmentList(level.registryAccess(), item, option, costs[option])) {
                    int id = holders.getId(instance.enchantment());
                    if (id != enchantClue[option]) {
                        oad2$secondClue[option] = id;
                        oad2$secondLevel[option] = instance.level();
                        break;
                    }
                }
            }
            broadcastChanges();
        });
    }
}
