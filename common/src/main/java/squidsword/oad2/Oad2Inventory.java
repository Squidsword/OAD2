package squidsword.oad2;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Every stack a player holds, wears or carries. Newer Inventory is Iterable; 1.21.1's isn't. */
public final class Oad2Inventory {

    public static List<ItemStack> stacks(Inventory inventory) {
        List<ItemStack> stacks = new ArrayList<>(inventory.items);
        stacks.addAll(inventory.armor);
        stacks.addAll(inventory.offhand);
        return stacks;
    }
}
