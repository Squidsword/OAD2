package squidsword.oad2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.research.Oad2OreBlock;
import squidsword.oad2.research.ResearchTableBlock;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class Oad2Blocks {

    public static Block RESEARCH_TABLE;
    public static final Map<Oad2Tier, Block> ORES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Block> DEEPSLATE_ORES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Block> GEM_BLOCKS = new EnumMap<>(Oad2Tier.class);

    public static void register(BiConsumer<ResourceLocation, Block> registrar) {
        ResourceLocation researchTable = Constants.id("research_table");
        RESEARCH_TABLE = new ResearchTableBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRAFTING_TABLE));
        registrar.accept(researchTable, RESEARCH_TABLE);

        for (Oad2Tier tier : Oad2Tier.values()) {
            ORES.put(tier, ore(registrar, tier.id() + "_ore", Blocks.DIAMOND_ORE, tier));
            DEEPSLATE_ORES.put(tier, ore(registrar, "deepslate_" + tier.id() + "_ore", Blocks.DEEPSLATE_DIAMOND_ORE, tier));
            ResourceLocation gemBlock = Constants.id(tier.id() + "_block");
            Block block = new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.DIAMOND_BLOCK));
            registrar.accept(gemBlock, block);
            GEM_BLOCKS.put(tier, block);
        }
    }

    private static Block ore(BiConsumer<ResourceLocation, Block> registrar, String name, Block base, Oad2Tier tier) {
        ResourceLocation id = Constants.id(name);
        Block block = new Oad2OreBlock(tier, tier.oreExperience(),
                BlockBehaviour.Properties.ofLegacyCopy(base));
        registrar.accept(id, block);
        return block;
    }
}
