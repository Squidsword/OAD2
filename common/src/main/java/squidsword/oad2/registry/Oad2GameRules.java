package squidsword.oad2.registry;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import squidsword.oad2.Constants;

import java.util.function.BiConsumer;

public final class Oad2GameRules {

    public static final GameRule<Boolean> BEDROCK_BREAKING = bool(GameRuleCategory.PLAYER);
    public static final GameRule<Boolean> BEDROCK_DROPS = bool(GameRuleCategory.DROPS);

    public static void register(BiConsumer<ResourceLocation, GameRule<?>> registrar) {
        registrar.accept(Constants.id("bedrock_breaking"), BEDROCK_BREAKING);
        registrar.accept(Constants.id("bedrock_drops"), BEDROCK_DROPS);
    }

    private static GameRule<Boolean> bool(GameRuleCategory category) {
        return new GameRule<>(category, GameRuleType.BOOL, BoolArgumentType.bool(), GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, true, FeatureFlagSet.of());
    }
}
