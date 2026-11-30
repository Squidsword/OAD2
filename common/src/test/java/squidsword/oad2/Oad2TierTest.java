package squidsword.oad2;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class Oad2TierTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    /** Netherite's 2031 tool and 37 armor durability, grown 1.2× a tier from Pink Sapphire up. */
    @Test
    void durabilityGrowsFromNetherite() {
        assertArrayEquals(new int[]{2437, 2925, 3510, 4211, 5054, 6065}, Arrays.stream(Oad2Tier.values()).mapToInt(tier -> tier.toolMaterial().durability()).toArray());
        assertArrayEquals(new int[]{44, 53, 64, 77, 92, 110}, Arrays.stream(Oad2Tier.values()).mapToInt(tier -> tier.armorMaterial().durability()).toArray());
    }
}
