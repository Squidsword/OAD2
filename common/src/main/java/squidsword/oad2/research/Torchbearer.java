package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Pink Sapphire's signature, with a Pink Sapphire pickaxe or better in hand: middle-clicking places a torch from the inventory. */
public final class Torchbearer {

    /** The slot a client sends in a pick-item packet to ask the server to place a torch. */
    public static final int PICK_SLOT = -1;

    /** Whether a middle-click should become a torch, as far as the player's side can tell. */
    public static boolean wouldPick(Player player) {
        return ResearchUpgrade.TORCHBEARER.isActive(player) && !torch(player).isEmpty();
    }

    /** Places a torch where the player is looking. Returns whether it took over the pick-block click. */
    public static boolean pick(Player player) {
        if (!ResearchUpgrade.TORCHBEARER.isActive(player)) {
            return false;
        }
        ItemStack torch = torch(player);
        if (torch.isEmpty() || !(player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) {
            return false;
        }
        BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, torch, hit);
        if (((BlockItem) torch.getItem()).place(context).consumesAction()) {
            player.swing(InteractionHand.MAIN_HAND, true);
            playPlaceSound(player, context.getClickedPos());
        }
        return true;
    }

    /** Vanilla leaves the placer's sound to their client, which never predicted this placement. */
    private static void playPlaceSound(Player player, BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer) {
            SoundType sound = player.level().getBlockState(pos).getSoundType();
            serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound.getPlaceSound()), SoundSource.BLOCKS,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F, player.getRandom().nextLong()));
        }
    }

    /** A carried torch, or with Everlit a torch from nowhere, so you needn't carry any. */
    private static ItemStack torch(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (isTorch(stack.getItem())) {
                return stack;
            }
        }
        return ResearchUpgrade.EVERLIT.isActive(player) ? new ItemStack(Items.TORCH) : ItemStack.EMPTY;
    }

    /** Plain and soul torches. A wall torch's block gives its standing item. */
    public static boolean isTorch(Item item) {
        return item == Items.TORCH || item == Items.SOUL_TORCH;
    }
}
