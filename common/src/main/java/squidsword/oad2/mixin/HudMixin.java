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

@Mixin(Hud.class)
public abstract class HudMixin {

    @Unique
    private static final Identifier OAD2_OVERLOADED_FULL = Constants.id("hud/armor_overloaded_full");
    @Unique
    private static final Identifier OAD2_OVERLOADED_HALF = Constants.id("hud/armor_overloaded_half");

    /** Armor above vanilla's 20 layers over the row from the left, like absorption over hearts. */
    @Inject(method = "extractArmor", at = @At("TAIL"))
    private static void oad2$overloadedArmor(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
        int overloaded = player.getArmorValue() - 20;
        int yLineArmor = yLineBase - (numHealthRows - 1) * healthRowHeight - 10;
        for (int i = 0; i * 2 < overloaded; i++) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, i * 2 + 1 < overloaded ? OAD2_OVERLOADED_FULL : OAD2_OVERLOADED_HALF, xLeft + i * 8, yLineArmor, 9, 9);
        }
    }
}
