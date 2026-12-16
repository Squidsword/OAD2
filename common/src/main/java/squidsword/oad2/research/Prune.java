package squidsword.oad2.research;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.function.Function;

/**
 * Mythril's Signature upgrade, with a Mythril axe or better in hand: the axe works as shears. It mines like them, shears mobs, cuts leads,
 * disarms tripwire, carves pumpkins and harvests hives. Blocks only drop as shears would while sneaking, so trees keep dropping saplings.
 */
public final class Prune {

    private static final ItemStack SHEARS = new ItemStack(Items.SHEARS);

    private static boolean holds(Player player, InteractionHand hand) {
        return ResearchUpgrade.PRUNE.isActive(player, player.getItemInHand(hand));
    }

    public static float speed(Player player, BlockState state, float speed) {
        return holds(player, InteractionHand.MAIN_HAND) ? Math.max(speed, SHEARS.getDestroySpeed(state)) : speed;
    }

    public static boolean harvests(Player player, BlockState state, boolean correct) {
        return correct || holds(player, InteractionHand.MAIN_HAND) && SHEARS.isCorrectToolForDrops(state);
    }

    /** While sneaking, blocks shears act on, or that an axe doesn't, drop as if sheared: leaves, grass, vines and cobwebs as themselves. */
    public static ItemStack dropsWith(Player player, BlockState state, ItemStack tool) {
        boolean shearable = SHEARS.getDestroySpeed(state) > 1 || !state.is(BlockTags.MINEABLE_WITH_AXE);
        return player.isShiftKeyDown() && shearable && holds(player, InteractionHand.MAIN_HAND) ? SHEARS.copy() : tool;
    }

    /** Cuts leads, then shears whatever vanilla shears would: sheep, mooshrooms, snow golems, bogged and the rest. */
    public static InteractionResult shear(Player player, Entity entity, InteractionHand hand) {
        if (!holds(player, hand)) {
            return InteractionResult.PASS;
        }
        ItemStack axe = player.getItemInHand(hand);
        if (entity.shearOffAllLeashConnections(player)) {
            axe.hurtAndBreak(1, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS;
        }
        if (!(entity instanceof Shearable shearable) || !shearable.readyForShearing()) {
            return InteractionResult.PASS;
        }
        if (player.level() instanceof ServerLevel level) {
            shearable.shear(level, SoundSource.PLAYERS, axe);
            entity.gameEvent(GameEvent.SHEAR, player);
            axe.hurtAndBreak(1, player, hand.asEquipmentSlot());
        }
        return InteractionResult.SUCCESS;
    }

    /** Tripwire checks the main hand for shears before it breaks, so a researched axe disarms it. */
    public static ItemStack disarmsWith(Player player, ItemStack held) {
        return holds(player, InteractionHand.MAIN_HAND) ? SHEARS : held;
    }

    /** Pumpkins and hives see shears in place of the axe, and whatever wear the shears took goes onto the axe. */
    public static InteractionResult useOn(Block block, ItemStack stack, Player player, InteractionHand hand, Function<ItemStack, InteractionResult> use) {
        if (!(block instanceof PumpkinBlock || block instanceof BeehiveBlock) || !holds(player, hand)) {
            return use.apply(stack);
        }
        ItemStack shears = SHEARS.copy();
        InteractionResult result = use.apply(shears);
        if (shears.getDamageValue() > 0) {
            stack.hurtAndBreak(shears.getDamageValue(), player, hand.asEquipmentSlot());
        }
        return result;
    }
}
