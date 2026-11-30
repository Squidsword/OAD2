package squidsword.oad2.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;

import java.util.Arrays;
import java.util.List;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Unique
    private static final Identifier OAD2_OVERLOADED_LEFT = Constants.id("hud/armor_overloaded_left");
    @Unique
    private static final Identifier OAD2_OVERLOADED_RIGHT = Constants.id("hud/armor_overloaded_right");
    /** Each point past 20 takes the color of the tier that first adds it. */
    @Unique
    private static final List<Oad2Tier> OAD2_OVERLOADED_TIERS = Arrays.stream(Oad2Tier.values())
            .filter(tier -> tier.overloadedArmor() > tier.previous().map(Oad2Tier::overloadedArmor).orElse(0))
            .toList();

    /** Armor above vanilla's 20 layers over the row from the left, half an icon per point, like absorption over hearts. */
    @Inject(method = "extractArmor", at = @At("TAIL"))
    private static void oad2$overloadedArmor(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
        int overloaded = Math.min(player.getArmorValue() - 20, OAD2_OVERLOADED_TIERS.size());
        int yLineArmor = yLineBase - (numHealthRows - 1) * healthRowHeight - 10;
        for (int point = 0; point < overloaded; point++) {
            Identifier half = point % 2 == 0 ? OAD2_OVERLOADED_LEFT : OAD2_OVERLOADED_RIGHT;
            int color = 0xFF000000 | OAD2_OVERLOADED_TIERS.get(point).nameColor();
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, half, xLeft + point / 2 * 8, yLineArmor, 9, 9, color);
        }
    }
}
