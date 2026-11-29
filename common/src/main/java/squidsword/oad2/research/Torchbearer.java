package squidsword.oad2.research;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Pink Sapphire's signature, with a Pink Sapphire pickaxe or better in hand: middle-clicking places a torch from the inventory. */
public final class Torchbearer {

    /** Places a torch where the player is looking. Returns whether it took over the pick-block click. */
    public static boolean pick(Player player) {
        if (!ResearchUpgrade.TORCHBEARER.isActive(player)) {
            return false;
        }
        ItemStack torch = torch(player.getInventory());
        if (torch.isEmpty() || !(player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) {
            return false;
        }
        ItemStack placed = ResearchUpgrade.EVERLIT.isActive(player) ? torch.copy() : torch;
        if (((BlockItem) torch.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, placed, hit)).consumesAction()) {
            player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        }
        return true;
    }

    private static ItemStack torch(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.TORCH) || stack.is(Items.SOUL_TORCH) || stack.is(Items.COPPER_TORCH)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
