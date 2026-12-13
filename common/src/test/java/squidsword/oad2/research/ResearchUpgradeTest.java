package squidsword.oad2.research;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResearchUpgradeTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    @Test
    void everyOreTeasesTwoOfItsOwnSignatures() {
        for (Oad2Tier tier : Oad2Tier.values()) {
            List<ResearchUpgrade> teasers = ResearchUpgrade.TEASERS.get(tier);
            assertEquals(2, teasers.size(), tier + " teasers");
            teasers.forEach(upgrade -> assertEquals(Optional.of(tier), upgrade.onlyAt(), upgrade + " teased for " + tier));
        }
    }
}
