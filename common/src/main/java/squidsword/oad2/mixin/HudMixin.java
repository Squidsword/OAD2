package squidsword.oad2.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import com.mojang.blaze3d.systems.RenderSystem;
import squidsword.oad2.research.MoltenCrown;
import net.minecraft.world.level.material.FogType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.compat.DetailArmorBarCompat;
import squidsword.oad2.platform.Services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mixin(Gui.class)
public abstract class HudMixin {

    @Unique
    private static final ResourceLocation OAD2_OVERLOADED_LEFT = Constants.id("hud/armor_overloaded_left");
    @Unique
    private static final ResourceLocation OAD2_OVERLOADED_RIGHT = Constants.id("hud/armor_overloaded_right");
    @Unique
    private static final boolean OAD2_DETAIL_ARMOR_BAR = Services.PLATFORM.isModLoaded(DetailArmorBarCompat.MOD_ID);

    /** Molten Crown: a red wash under the HUD while the camera is in lava. */
    @Inject(method = "renderCameraOverlays", at = @At("HEAD"))
    private void oad2$lavaTint(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameRenderer.getMainCamera().getFluidInCamera() == FogType.LAVA && MoltenCrown.sees(minecraft.getCameraEntity())) {
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), MoltenCrown.LAVA_TINT);
        }
    }

    /** Armor above vanilla's 20, half an icon per point. On vanilla's grey bar, color alone reads as extra, so it layers over the row from the left. */
    @Inject(method = "renderArmor", at = @At("RETURN"))
    private static void oad2$overloadedArmor(GuiGraphics graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
        int yLineArmor = yLineBase - (numHealthRows - 1) * healthRowHeight - 10;
        if (OAD2_DETAIL_ARMOR_BAR) {
            if (!DetailArmorBarCompat.drawsOverflow()) {
                DetailArmorBarCompat.extractOverloaded(graphics, player, xLeft, yLineArmor - 10);
            }
            return;
        }
        List<Oad2Tier> tiers = oad2$overloadedTiers();
        int overloaded = Math.min(player.getArmorValue() - 20, tiers.size());
        RenderSystem.enableBlend();
        for (int point = 0; point < overloaded; point++) {
            ResourceLocation half = point % 2 == 0 ? OAD2_OVERLOADED_LEFT : OAD2_OVERLOADED_RIGHT;
            int color = tiers.get(point).nameColor();
            RenderSystem.setShaderColor((color >> 16 & 0xFF) / 255F, (color >> 8 & 0xFF) / 255F, (color & 0xFF) / 255F, 1F);
            graphics.blitSprite(half, xLeft + point / 2 * 8, yLineArmor, 9, 9);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    /** Each point past 20 takes the color of the tier that first adds it. */
    @Unique
    private static List<Oad2Tier> oad2$overloadedTiers() {
        List<Oad2Tier> tiers = new ArrayList<>();
        for (Oad2Tier tier : Oad2Tier.values()) {
            int added = tier.overloadedArmor() - tier.previous().map(Oad2Tier::overloadedArmor).orElse(0);
            tiers.addAll(Collections.nCopies(Math.max(0, added), tier));
        }
        return tiers;
    }
}
