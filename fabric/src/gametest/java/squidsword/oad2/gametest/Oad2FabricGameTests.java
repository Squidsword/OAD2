package squidsword.oad2.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class Oad2FabricGameTests {

    @GameTest
    public void deepdelve(GameTestHelper helper) {
        ResearchGameTests.deepdelveMinesDeepslateTwiceAsFast(helper);
    }

    @GameTest
    public void moltenEdge(GameTestHelper helper) {
        ResearchGameTests.moltenEdgeHitsBurningTargetsHarder(helper);
    }

    @GameTest
    public void undying(GameTestHelper helper) {
        ResearchGameTests.undyingSometimesKeepsTheTotem(helper);
    }

    @GameTest
    public void damageReduction(GameTestHelper helper) {
        ResearchGameTests.damageReductionSoftensHits(helper);
    }

    @GameTest
    public void unshaken(GameTestHelper helper) {
        ResearchGameTests.unshakenIgnoresFireballBlasts(helper);
    }
}
