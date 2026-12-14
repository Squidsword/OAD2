package squidsword.oad2.gametest;

import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import squidsword.oad2.Constants;

import java.util.Collection;

@Mod("oad2_gametest")
public class Oad2NeoForgeGameTests {

    public Oad2NeoForgeGameTests(IEventBus eventBus) {
        eventBus.addListener(RegisterGameTestsEvent.class, event -> event.register(Oad2NeoForgeGameTests.class));
    }

    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        return Oad2GameTests.tests(Constants.id("empty").toString());
    }
}
