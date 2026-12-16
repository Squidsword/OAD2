package squidsword.oad2.research;

import squidsword.oad2.Oad2Inventory;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.config.Oad2Config;

/** Pink Sapphire's Signature upgrade, worn with Pink Sapphire leggings or better: you gain 20% more experience and pick it up from twice as far. */
public final class Siphon {

    private static final double VANILLA_RANGE = 8.0;

    /** Siphon's bonus multiplies with Harvest's and the Signature Collection's. Fractions round randomly, so small orbs still benefit. */
    public static int experience(Player player, int amount) {
        if (amount <= 0 || player.level().isClientSide()) {
            return amount;
        }
        double boosted = amount * (ResearchUpgrade.SIPHON.isActive(player) ? Oad2Config.SIPHON_EXPERIENCE.get() : 1) * (1 + harvestBonus(player) / 100) * SignatureCollection.multiplier(player);
        int whole = (int) boosted;
        return whole + (player.getRandom().nextDouble() < boosted - whole ? 1 : 0);
    }

    /** Harvest's experience percent, from the best OAD2 hoe the player carries. */
    private static double harvestBonus(Player player) {
        Oad2Tier best = null;
        for (ItemStack stack : Oad2Inventory.stacks(player.getInventory())) {
            Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
            if (tier != null && stack.is(ItemTags.HOES) && (best == null || tier.ordinal() > best.ordinal())) {
                best = tier;
            }
        }
        return best == null ? 0 : Services.PLATFORM.getResearch(player).value(ResearchUpgrade.CROP_HARVEST, 1, best);
    }

    public static double range(Player player) {
        return ResearchUpgrade.SIPHON.isActive(player) ? Oad2Config.SIPHON_RANGE.get() : VANILLA_RANGE;
    }

    /** The nearest researched player in the wider range. */
    public static @Nullable Player nearest(Entity orb) {
        return orb.level().getNearestPlayer(orb.getX(), orb.getY(), orb.getZ(), Oad2Config.SIPHON_RANGE.get(),
                entity -> !entity.isSpectator() && ResearchUpgrade.SIPHON.isActive((Player) entity));
    }
}
