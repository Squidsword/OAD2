package squidsword.oad2.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import squidsword.oad2.Constants;

import java.util.Map;
import java.util.function.Consumer;

@Mod("oad2_gametest")
public class Oad2NeoForgeGameTests {

    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "deepdelve", ResearchGameTests::deepdelveMinesDeepslateTwiceAsFast,
            "molten_edge", ResearchGameTests::moltenEdgeQuickensFireAspect,
            "undying", ResearchGameTests::undyingSometimesKeepsTheTotem,
            "voidstep", ResearchGameTests::voidstepCushionsEnderPearls,
            "limitless", ResearchGameTests::limitlessLiftsTheAnvilCap,
            "royal_draught", ResearchGameTests::royalDraughtLengthensPotions,
            "quickfire", ResearchGameTests::quickfireSpeedsSmelting,
            "damage_reduction", ResearchGameTests::damageReductionSoftensHits,
            "unshaken", ResearchGameTests::unshakenIgnoresFireballBlasts);

    public Oad2NeoForgeGameTests(IEventBus eventBus) {
        eventBus.addListener(RegisterEvent.class, event -> event.register(Registries.TEST_FUNCTION,
                helper -> TESTS.forEach((name, test) -> helper.register(Constants.id(name), test))));
        eventBus.addListener(RegisterGameTestsEvent.class, event -> {
            Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(Constants.id("default"));
            TESTS.keySet().forEach(name -> event.registerTest(Constants.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, Constants.id(name)),
                    new TestData<>(environment, Constants.id("empty"), 100, 0, true))));
        });
    }
}
