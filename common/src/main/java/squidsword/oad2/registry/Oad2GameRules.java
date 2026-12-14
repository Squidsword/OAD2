package squidsword.oad2.registry;

import net.minecraft.world.level.GameRules;

public final class Oad2GameRules {

    public static GameRules.Key<GameRules.BooleanValue> BEDROCK_BREAKING;
    public static GameRules.Key<GameRules.BooleanValue> BEDROCK_DROPS;

    /** 1.21.1's game rules have no namespace, so they're camel-cased like vanilla's. */
    public static void register() {
        BEDROCK_BREAKING = GameRules.register("oad2BedrockBreaking", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));
        BEDROCK_DROPS = GameRules.register("oad2BedrockDrops", GameRules.Category.DROPS, GameRules.BooleanValue.create(true));
    }
}
