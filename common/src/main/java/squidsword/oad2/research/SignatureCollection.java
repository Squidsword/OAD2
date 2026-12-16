package squidsword.oad2.research;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.tooltip.Oad2Tooltips;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import squidsword.oad2.config.Oad2Config;

/** Every Signature owned adds 1% to five final multipliers: damage dealt after mitigation, experience, crop growth, mob loot and ore drops. */
public final class SignatureCollection {

    public static final List<String> STATS = List.of("damage", "experience", "growth", "mob_loot", "ore_drops");
    /** The enabled Signatures, which the collection counts out of. */
    public static List<ResearchUpgrade> signatures() {
        return Arrays.stream(ResearchUpgrade.values()).filter(upgrade -> upgrade.onlyAt().filter(upgrade::appliesTo).isPresent()).toList();
    }

    public static int owned(ResearchData research) {
        return (int) signatures().stream().filter(upgrade -> research.has(upgrade, upgrade.onlyAt().orElseThrow())).count();
    }

    public static double percent(ResearchData research) {
        return owned(research) * Oad2Config.COLLECTION_PERCENT_EACH.get();
    }

    public static double percent(Player player) {
        return percent(Services.PLATFORM.getResearch(player));
    }

    /** The tooltip behind the collection's "?": the count, each Final bonus in a rainbow of tier colors from Black Opal to Eternium, and what "Final" means. */
    public static Component details(ResearchData research) {
        int owned = owned(research);
        String value = "+" + Oad2Tooltips.amount(percent(research), true);
        MutableComponent text = Component.translatable(owned == 1 ? "research.oad2.collection.collected.one" : "research.oad2.collection.collected", count(owned))
                .append("\n\n").append(Component.translatable("research.oad2.collection.granting").withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < STATS.size(); i++) {
            text.append("\n").append(Component.literal(value).withColor(Oad2Tier.values()[i + 1].nameColor()))
                    .append(" ").append(Component.translatable("research.oad2.collection." + STATS.get(i)));
        }
        return text.append("\n\n").append(Component.translatable("research.oad2.collection.final").withStyle(ChatFormatting.GRAY));
    }

    /** The owned count, in the same green as the gain that rises from it. */
    public static Component count(int owned) {
        return Component.literal(String.valueOf(owned)).withColor(ResearchWidgets.MASTERED & 0xFFFFFF);
    }

    public static double multiplier(Player player) {
        return 1 + percent(player) / 100;
    }

    /** Final Damage Boost: a player's hits grow after armor and Protection, so the boost doesn't double as armor penetration. */
    public static float damage(DamageSource source, float damage) {
        return source.getEntity() instanceof Player player ? (float) (damage * multiplier(player)) : damage;
    }

    /** Final Mob Loot: each stackable drop from a player's kill can come with extra copies. Gear and other single items stay single. */
    public static Consumer<ItemStack> loot(Player killer, ServerLevel level, Consumer<ItemStack> output) {
        double percent = percent(killer);
        return stack -> {
            int extra = stack.isStackable() ? ResearchMining.rolls(stack.getCount() * percent, level) : 0;
            ItemStack bonus = stack.copyWithCount(extra);
            output.accept(stack);
            if (extra > 0) {
                output.accept(bonus);
            }
        };
    }
}
