package squidsword.oad2.research;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;

/** Pink Sapphire's signature, with a Pink Sapphire pickaxe or better in hand: right-clicking with an empty off hand places a torch from the inventory. */
public final class Torchbearer {

    public static InteractionResult place(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getHand() != InteractionHand.MAIN_HAND || !player.getOffhandItem().isEmpty() || !ResearchUpgrade.TORCHBEARER.isActive(player)) {
            return InteractionResult.PASS;
        }
        ItemStack torch = torch(player.getInventory());
        if (torch.isEmpty()) {
            return InteractionResult.PASS;
        }
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        return ((BlockItem) torch.getItem()).place(new BlockPlaceContext(player, context.getHand(), torch, hit));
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
