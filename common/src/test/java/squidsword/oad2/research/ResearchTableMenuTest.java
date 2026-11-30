package squidsword.oad2.research;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;

import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResearchTableMenuTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    @Test
    void buttonIdsAreDistinctAndContiguous() {
        TreeSet<Integer> ids = new TreeSet<>();
        int count = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            ids.add(ResearchTableMenu.discoverButton(tier));
            ids.add(ResearchTableMenu.consumeButton(tier));
            ids.add(ResearchTableMenu.seenButton(ResearchTableMenu.discoveredTutorial(tier)));
            count += 3;
            for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
                ids.add(ResearchTableMenu.upgradeButton(tier, upgrade));
                count++;
            }
        }
        ids.add(ResearchTableMenu.consumeButton(null));
        ids.add(ResearchTableMenu.seenButton(ResearchTableMenu.WELCOME_TUTORIAL));
        ids.add(ResearchTableMenu.seenButton(ResearchTableMenu.MASTERY_TUTORIAL));
        count += 3;

        assertEquals(count, ids.size());
        assertEquals(0, ids.first());
        assertEquals(count - 1, ids.last());
    }
}
