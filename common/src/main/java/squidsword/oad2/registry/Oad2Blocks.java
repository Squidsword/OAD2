package squidsword.oad2.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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

    public static void register(BiConsumer<Identifier, Block> registrar) {
        Identifier researchTable = Constants.id("research_table");
        RESEARCH_TABLE = new ResearchTableBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRAFTING_TABLE).setId(ResourceKey.create(Registries.BLOCK, researchTable)));
        registrar.accept(researchTable, RESEARCH_TABLE);

        for (Oad2Tier tier : Oad2Tier.values()) {
            ORES.put(tier, ore(registrar, tier.id() + "_ore", Blocks.DIAMOND_ORE, tier));
            DEEPSLATE_ORES.put(tier, ore(registrar, "deepslate_" + tier.id() + "_ore", Blocks.DEEPSLATE_DIAMOND_ORE, tier));
            Identifier gemBlock = Constants.id(tier.id() + "_block");
            Block block = new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.DIAMOND_BLOCK).setId(ResourceKey.create(Registries.BLOCK, gemBlock)));
            registrar.accept(gemBlock, block);
            GEM_BLOCKS.put(tier, block);
        }
    }

    private static Block ore(BiConsumer<Identifier, Block> registrar, String name, Block base, Oad2Tier tier) {
        Identifier id = Constants.id(name);
        Block block = new Oad2OreBlock(tier, tier.oreExperience(),
                BlockBehaviour.Properties.ofLegacyCopy(base).setId(ResourceKey.create(Registries.BLOCK, id)));
        registrar.accept(id, block);
        return block;
    }
}
