package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.TestPlatformHelper;

import java.util.Optional;
import java.util.TreeSet;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResearchTableMenuTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    /** Runs the server-side constructor's sync without a real level. */
    private static final ContainerLevelAccess SERVER = new ContainerLevelAccess() {
        @Override
        public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> action) {
            return Optional.ofNullable(action.apply(null, BlockPos.ZERO));
        }
    };

    @AfterEach
    void reset() {
        TestPlatformHelper.research = ResearchData.EMPTY;
    }

    @Test
    void buttonIdsAreDistinctAndContiguous() {
        TreeSet<Integer> ids = new TreeSet<>();
        int count = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            ids.add(ResearchTableMenu.discoverButton(tier));
            ids.add(ResearchTableMenu.consumeButton(tier));
            count += 2;
            for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
                ids.add(ResearchTableMenu.upgradeButton(tier, upgrade));
                count++;
            }
        }
        ids.add(ResearchTableMenu.consumeButton(null));
        count++;

        assertEquals(count, ids.size());
        assertEquals(0, ids.first());
        assertEquals(count - 1, ids.last());
    }

    /** 40000 sets the low half's sign bit, which the client reads back sign-extended. 70000 needs the high half. */
    @Test
    void consumedCountsSurviveTheShortDataPackets() {
        TestPlatformHelper.research = ResearchData.EMPTY.consume(null, 40_000).consume(Oad2Tier.ETERNIUM, 70_000);

        ResearchTableMenu client = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));

        assertEquals(40_000, client.consumed(null));
        assertEquals(70_000, client.consumed(Oad2Tier.ETERNIUM));
        assertEquals(TestPlatformHelper.research.singularityBonus(), client.singularityBonus(), 1e-9);
    }

    @Test
    void levelsAndDiscoveriesSyncToTheirOwnSlots() {
        TestPlatformHelper.research = ResearchData.EMPTY
                .discover(Oad2Tier.MYTHRIL)
                .upgrade(Oad2Tier.MYTHRIL, ResearchUpgrade.KINSHIP)
                .mine(Oad2Tier.AETHERITE);

        ResearchTableMenu client = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));

        assertTrue(client.isDiscovered(Oad2Tier.MYTHRIL));
        assertFalse(client.isDiscovered(Oad2Tier.BLACK_OPAL));
        assertEquals(1, client.level(Oad2Tier.MYTHRIL, ResearchUpgrade.KINSHIP));
        assertEquals(0, client.level(Oad2Tier.MYTHRIL, ResearchUpgrade.KINDRED));
        assertEquals(1, client.mined(Oad2Tier.AETHERITE));
    }

    @Test
    void aTierUnlocksOnceThePreviousOneIsMaxed() {
        TestPlatformHelper.research = ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE);
        ResearchTableMenu fresh = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));
        assertFalse(fresh.isUnlockable(Oad2Tier.PINK_SAPPHIRE));
        assertFalse(fresh.isUnlockable(Oad2Tier.BLACK_OPAL));

        TestPlatformHelper.research = TestPlatformHelper.research.withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE);
        ResearchTableMenu maxed = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));
        assertTrue(maxed.isMaxed(Oad2Tier.PINK_SAPPHIRE));
        assertTrue(maxed.isUnlockable(Oad2Tier.BLACK_OPAL));
        assertFalse(maxed.isUnlockable(Oad2Tier.MYTHRIL));
    }

    /** Diamond unveils with the first tier, each tier with the next one, and Eternium with itself. */
    @Test
    void singularityMaterialsUnveilAsTiersAreMastered() {
        TestPlatformHelper.research = ResearchData.EMPTY.withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE);
        ResearchTableMenu menu = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));
        assertTrue(menu.isSingularityOpen());
        assertFalse(menu.isUnveiled(Oad2Tier.PINK_SAPPHIRE));

        TestPlatformHelper.research = TestPlatformHelper.research.withMaxedUpgrades(Oad2Tier.BLACK_OPAL).withMaxedUpgrades(Oad2Tier.ETERNIUM);
        menu = clientCopyOf(new ResearchTableMenu(0, inventory(), SERVER));
        assertTrue(menu.isUnveiled(Oad2Tier.PINK_SAPPHIRE));
        assertFalse(menu.isUnveiled(Oad2Tier.BLACK_OPAL));
        assertTrue(menu.isUnveiled(Oad2Tier.ETERNIUM));
    }

    private static Inventory inventory() {
        return new Inventory(null, new EntityEquipment());
    }

    /** Sends every data slot through the 16-bit truncation that ClientboundContainerSetDataPacket applies. */
    private static ResearchTableMenu clientCopyOf(ResearchTableMenu server) {
        ResearchTableMenu client = new ResearchTableMenu(0, inventory());
        server.addSlotListener(new ContainerListener() {
            @Override
            public void slotChanged(AbstractContainerMenu container, int slotIndex, ItemStack itemStack) {
            }

            @Override
            public void dataChanged(AbstractContainerMenu container, int id, int value) {
                client.setData(id, (short) value);
            }
        });
        return client;
    }
}
