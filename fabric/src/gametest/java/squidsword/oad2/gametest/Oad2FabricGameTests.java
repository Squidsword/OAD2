package squidsword.oad2.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

import java.util.Collection;

public class Oad2FabricGameTests {

    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return Oad2GameTests.tests(FabricGameTest.EMPTY_STRUCTURE);
    }
}
