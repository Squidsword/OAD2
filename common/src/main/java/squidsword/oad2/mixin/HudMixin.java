package squidsword.oad2.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Unique
    private static final Identifier OAD2_OVERLOADED_FULL = Constants.id("hud/armor_overloaded_full");
    @Unique
    private static final Identifier OAD2_OVERLOADED_HALF = Constants.id("hud/armor_overloaded_half");

    /** Armor above vanilla's 20 layers over the row from the left, like absorption over hearts, tinted by the highest tier worn. */
    @Inject(method = "extractArmor", at = @At("TAIL"))
    private static void oad2$overloadedArmor(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
        int overloaded = player.getArmorValue() - 20;
        int yLineArmor = yLineBase - (numHealthRows - 1) * healthRowHeight - 10;
        int color = 0xFF000000 | oad2$highestWornTier(player).map(HudMixin::oad2$overloadColor).orElse(0xFFFFFF);
        for (int i = 0; i * 2 < overloaded; i++) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, i * 2 + 1 < overloaded ? OAD2_OVERLOADED_FULL : OAD2_OVERLOADED_HALF, xLeft + i * 8, yLineArmor, 9, 9, color);
        }
    }

    /** Pale name colors wash out against the vanilla icons: Mythril takes its green highlight, Eternium a glowing near-white pink. */
    @Unique
    private static int oad2$overloadColor(Oad2Tier tier) {
        return switch (tier) {
            case MYTHRIL -> tier.subColor();
            case ETERNIUM -> 0xFFDDFC;
            default -> tier.nameColor();
        };
    }

    @Unique
    private static Optional<Oad2Tier> oad2$highestWornTier(Player player) {
        return Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
                .map(slot -> Oad2Items.TIERS.get(player.getItemBySlot(slot).getItem()))
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder());
    }
}
