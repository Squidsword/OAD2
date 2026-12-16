package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;
import java.util.Optional;

/** Everything that happens when a player breaks a block: Discovery counting, Yield, Excavation and the Signature Collection's ore drops. */
public final class ResearchMining {

    private static final TagKey<net.minecraft.world.level.block.Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));

    /** The tier whose Discovery this ore feeds: Diamond Ore feeds Pink Sapphire, Pink Sapphire Ore feeds Black Opal, and so on. */
    public static Optional<Oad2Tier> feeds(BlockState state) {
        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
            return Optional.of(Oad2Tier.values()[0]);
        }
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (state.is(Oad2Blocks.ORES.get(tier)) || state.is(Oad2Blocks.DEEPSLATE_ORES.get(tier))) {
                return tier.next();
            }
        }
        return Optional.empty();
    }

    public static void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel) || player.hasInfiniteMaterials()) {
            return;
        }
        boolean placed = isTracked(state) && Services.PLATFORM.isPlayerPlaced(level, pos);
        if (placed) {
            Services.PLATFORM.setPlayerPlaced(level, pos, false);
        }
        if (!player.hasCorrectToolForDrops(state)) {
            return;
        }
        ResearchData research = Services.PLATFORM.getResearch(player);
        ItemStack tool = Symbiosis.tool(player, state);

        if (!placed) {
            feeds(state).ifPresent(tier -> Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).mine(tier)));
            Oad2Tier toolTier = Oad2Items.TIERS.get(tool.getItem());
            boolean gathering = state.is(ORES) && tool.is(ItemTags.PICKAXES) || state.is(BlockTags.LOGS) && tool.is(ItemTags.AXES);
            boolean yields = toolTier != null && gathering;
            boolean ore = state.is(ORES);
            if ((yields || ore) && !hasSilkTouch(serverLevel, tool)) {
                List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, level.getBlockEntity(pos), player, tool);
                if (!drops.isEmpty()) {
                    ItemStack extra = drops.getFirst().copyWithCount(1);
                    int count = drops.getFirst().getCount();
                    int extras = yields ? rolls(count * research.value(ResearchUpgrade.BONUS_ORE, 0, toolTier), serverLevel) : 0;
                    if (ore) {
                        extras += rolls((count + extras) * SignatureCollection.percent(research), serverLevel);
                    }
                    for (int i = extras; i > 0; i--) {
                        Block.popResource(level, pos, extra.copy());
                    }
                }
            }
        }
    }

    /** Blocks whose natural copies earn research or Yield, so player-placed ones are remembered and excluded. */
    private static boolean isTracked(BlockState state) {
        return feeds(state).isPresent() || state.is(ORES) || state.is(BlockTags.LOGS);
    }

    public static void onBlockPlaced(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide() && isTracked(state)) {
            Services.PLATFORM.setPlayerPlaced(level, pos, true);
        }
    }

    /** A piston carries the placed mark along with the blocks it moves, so pushing placed ore can't launder it into natural ore. */
    public static void onPistonMoved(Level level, List<BlockPos> moved, Direction direction) {
        if (level.isClientSide()) {
            return;
        }
        List<BlockPos> placed = moved.stream().filter(pos -> Services.PLATFORM.isPlayerPlaced(level, pos)).map(pos -> pos.relative(direction)).toList();
        for (BlockPos pos : moved) {
            Services.PLATFORM.setPlayerPlaced(level, pos, false);
            Services.PLATFORM.setPlayerPlaced(level, pos.relative(direction), false);
        }
        placed.forEach(pos -> Services.PLATFORM.setPlayerPlaced(level, pos, true));
    }

    /**
     * Extra copies for a percent chance. Anything past 100% is guaranteed, and the rest rolls,
     * so 120% means always one extra plus a 20% chance of a second.
     */
    public static int rolls(double percent, ServerLevel level) {
        int guaranteed = (int) (percent / 100);
        return guaranteed + (level.getRandom().nextDouble() * 100 < percent - guaranteed * 100 ? 1 : 0);
    }

    private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), tool) > 0;
    }
}
