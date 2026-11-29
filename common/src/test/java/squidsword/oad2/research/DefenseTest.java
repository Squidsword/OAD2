package squidsword.oad2.research;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefenseTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    private static final double EPSILON = 1e-5;

    /** Toughness 48 wears 20 / 14 off 23 armor. Protection IV on four pieces is 16 points, 64%, then 48% FDR. */
    @Test
    void maxedEterniumWithProtectionFour() {
        Defense defense = new Defense(23, 48, 16, 48);
        assertEquals(0.92, defense.armorBlocked(), EPSILON);
        assertEquals(14, defense.penetrationResistance(), EPSILON);
        assertEquals(20 * (1 - (23 - 20 / 14.0) / 25) * 0.36 * 0.52, defense.taken(20), EPSILON);
    }

    /** The cap holds armor past 23 points to 92%, but erosion still starts from the real total. */
    @Test
    void armorPastTheCapIsCappedAfterErosion() {
        Defense defense = new Defense(30, 0, 0, 0);
        assertEquals(0.92, defense.armorBlocked(), EPSILON);
        assertEquals(10 * (1 - 23 / 25.0), defense.taken(10), EPSILON);
        assertEquals(40 * (1 - 10 / 25.0), defense.taken(40), EPSILON);
    }

    /** 20 armor and 8 toughness lose one point per 4 damage, and a hit can't wear armor below a fifth of itself. */
    @Test
    void plainDiamond() {
        Defense defense = new Defense(20, 8, 0, 0);
        assertEquals(8, defense.taken(20), EPSILON);
        assertEquals(100 * (1 - 4 / 25.0), defense.taken(100), EPSILON);
    }
}
