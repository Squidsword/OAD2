package squidsword.oad2.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.network.GearSync;
import squidsword.oad2.platform.TestPlatformHelper;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchUpgrade;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Oad2ConfigTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    @AfterEach
    void unload() {
        Oad2Config.SPEC.acceptConfig(null);
        Oad2Config.SPEC.resetCaches(ModConfigSpec.RestartType.WORLD);
    }

    /** Loads a file the way the loaders do: parsed, corrected against the spec, then handed over. */
    private static void load(String toml) {
        CommentedConfig config = TomlFormat.instance().createParser().parse(toml);
        Oad2Config.SPEC.correct(config);
        Oad2Config.SPEC.acceptConfig(new IConfigSpec.ILoadedConfig() {
            @Override
            public CommentedConfig config() {
                return config;
            }

            @Override
            public void save() {
            }
        });
    }

    /** A fresh file, written out and read back, still holds every shipped float exactly. */
    @Test
    void aWrittenDefaultFileReadsBackAsTheShippedValues() {
        CommentedConfig fresh = CommentedConfig.inMemory();
        Oad2Config.SPEC.correct(fresh);
        load(TomlFormat.instance().createWriter().writeToString(fresh));

        assertEquals(Arrays.stream(Oad2Tier.values()).map(Oad2Tier::defaults).toList(), Oad2Tier.allStats());
        assertEquals(0.5F, ResearchUpgrade.COMBAT.effects().getFirst().step());
        assertEquals(0.2F, ResearchUpgrade.COMBAT.effects().get(1).step());
    }

    @Test
    void garbageAndMissingKeysFallBackToDefaults() {
        load("""
                [discovery]
                rarity_curve = "lots"
                [upgrades.combat]
                prices = "free"
                """);

        assertEquals(384.0, Oad2Config.RARITY_CURVE.get());
        assertEquals(512, Oad2Config.MINED_CAP.get());
        assertEquals(List.of(8, 12), Oad2Config.prices(ResearchUpgrade.COMBAT));
    }

    /** A reload takes a whole number where a decimal belongs, and a file that isn't TOML changes nothing. */
    @Test
    void reloadReadsTheEditedFile(@TempDir Path folder) throws IOException {
        load("");
        TestPlatformHelper.configFile = folder.resolve("oad2-server.toml");
        Files.writeString(TestPlatformHelper.configFile, """
                [discovery]
                rarity_curve = 400
                mined_cap = "many"
                """);

        assertTrue(ConfigEvents.reload());
        assertEquals(400.0, Oad2Config.RARITY_CURVE.get());
        assertEquals(512, Oad2Config.MINED_CAP.get());

        Files.writeString(TestPlatformHelper.configFile, "[discovery");
        assertFalse(ConfigEvents.reload());
        assertEquals(400.0, Oad2Config.RARITY_CURVE.get());
    }

    @Test
    void aDisabledUpgradeCountsForNothingButKeepsItsLevels() {
        ResearchData research = ResearchData.EMPTY.upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT).upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT);
        load("""
                [upgrades.combat]
                enabled = false
                """);

        assertEquals(0, research.level(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT));
        assertEquals(0, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.ETERNIUM));
        assertFalse(ResearchUpgrade.COMBAT.appliesTo(Oad2Tier.PINK_SAPPHIRE));

        unload();
        assertEquals(2, research.level(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT));
    }

    @Test
    void aChangedStepChangesTheValue() {
        ResearchData research = ResearchData.EMPTY.upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT).upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT);
        load("""
                [upgrades.combat]
                combat_damage_per_level = 1.25
                """);

        assertEquals(2.5, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.ETERNIUM), 1e-9);
    }

    /** "40%" is only written into the shipped line, so a tuned chance switches to the line that takes it as an argument. */
    @Test
    void aTunedNumberSwitchesToTheTunedDescription() {
        assertEquals("research.oad2.description.skyward", ((TranslatableContents) ResearchUpgrade.SKYWARD.description().getContents()).getKey());
        load("""
                [upgrades.skyward]
                save_chance = 0.55
                """);

        TranslatableContents tuned = (TranslatableContents) ResearchUpgrade.SKYWARD.description().getContents();
        assertEquals("research.oad2.description.skyward.tuned", tuned.getKey());
        assertArrayEquals(new Object[]{"55%"}, tuned.getArgs());
    }

    @Test
    void gearStatsSurviveTheTripToTheClient() {
        load("""
                [tiers.mythril]
                helmet_armor = 7
                armor_toughness = 4.3
                attack_damage = 12.5
                """);
        GearSync sent = GearSync.current();
        ByteBuf buffer = Unpooled.buffer();
        GearSync.CODEC.encode(buffer, sent);

        GearSync received = GearSync.CODEC.decode(buffer);
        assertEquals(sent, received);
        assertEquals(7, received.stats().get(Oad2Tier.MYTHRIL.ordinal()).helmetArmor());
        assertEquals(4.3F, received.stats().get(Oad2Tier.MYTHRIL.ordinal()).toughness());
    }
}
