package squidsword.oad2.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class Oad2Blocks {

    public static final Map<Oad2Tier, Block> ORES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Block> DEEPSLATE_ORES = new EnumMap<>(Oad2Tier.class);

    public static void register(BiConsumer<Identifier, Block> registrar) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            ORES.put(tier, ore(registrar, tier.id() + "_ore", Blocks.DIAMOND_ORE, tier));
            DEEPSLATE_ORES.put(tier, ore(registrar, "deepslate_" + tier.id() + "_ore", Blocks.DEEPSLATE_DIAMOND_ORE, tier));
        }
    }

    private static Block ore(BiConsumer<Identifier, Block> registrar, String name, Block base, Oad2Tier tier) {
        Identifier id = Constants.id(name);
        Block block = new DropExperienceBlock(tier.oreExperience(),
                BlockBehaviour.Properties.ofLegacyCopy(base).setId(ResourceKey.create(Registries.BLOCK, id)));
        registrar.accept(id, block);
        return block;
    }
}
