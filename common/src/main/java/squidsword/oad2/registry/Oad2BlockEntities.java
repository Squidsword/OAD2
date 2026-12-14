package squidsword.oad2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import squidsword.oad2.Constants;
import squidsword.oad2.research.ResearchTableBlockEntity;

import java.util.Set;
import java.util.function.BiConsumer;

public final class Oad2BlockEntities {

    public static BlockEntityType<ResearchTableBlockEntity> RESEARCH_TABLE;

    public static void register(BiConsumer<ResourceLocation, BlockEntityType<?>> registrar) {
        RESEARCH_TABLE = new BlockEntityType<>(ResearchTableBlockEntity::new, Set.of(Oad2Blocks.RESEARCH_TABLE));
        registrar.accept(Constants.id("research_table"), RESEARCH_TABLE);
    }
}
