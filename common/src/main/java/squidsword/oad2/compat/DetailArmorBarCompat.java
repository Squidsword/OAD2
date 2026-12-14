package squidsword.oad2.compat;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.DetailArmorBarAPI;
import com.redlimerl.detailab.api.render.ArmorBarRenderManager;
import com.redlimerl.detailab.api.render.BarRenderManager.Texture;
import com.redlimerl.detailab.api.render.TextureOffset;
import com.redlimerl.detailab.config.DetailArmorBarConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Gives each tier its own icon in Detail Armor Bar, and hands armor past 20 to OAD2's overflow. Only call it when that mod is loaded. */
public final class DetailArmorBarCompat {

    public static final String MOD_ID = "detailabreconst";
    private static final ResourceLocation ICONS = Constants.id("textures/gui/armor_bar.png");
    private static final ResourceLocation OUTLINES = ResourceLocation.fromNamespaceAndPath("detailab", "textures/armor_bar.png");
    private static final ResourceLocation ARMOR_EMPTY = ResourceLocation.withDefaultNamespace("hud/armor_empty");
    /** Each tier's icons sit side by side: full, left half, right half. */
    private static final int ICONS_WIDTH = 27 * Oad2Tier.values().length;
    /** Its own overflow setting, added in 5.3.3. Older versions always stack armor past 20 into the bar. */
    private static final boolean HAS_OVERFLOW_SETTING = hasOverflowSetting();

    public static void register() {
        if (HAS_OVERFLOW_SETTING) {
            DetailArmorBar.getConfig().getOptions().toggleArmorOverflow = false;
        }
        Texture outline = new Texture(OUTLINES, 128, 128, new TextureOffset(9, 0));
        Texture outlineHalf = new Texture(OUTLINES, 128, 128, new TextureOffset(27, 0));
        for (Oad2Tier tier : Oad2Tier.values()) {
            int x = 27 * tier.ordinal();
            ArmorBarRenderManager render = new ArmorBarRenderManager(new Texture(ICONS, ICONS_WIDTH, 9, new TextureOffset(x, 0)),
                    new Texture(ICONS, ICONS_WIDTH, 9, new TextureOffset(x + 9, 0)), outline, outlineHalf);
            DetailArmorBarAPI.customArmorBarBuilder().armor(Oad2Items.ARMOR.get(tier).values().toArray(Item[]::new)).render(stack -> render).register();
        }
    }

    /** Armor past 20 in a row above the bar, each point in the icon of the piece that adds it, like Detail Armor Bar's own row. */
    public static void extractOverloaded(GuiGraphics graphics, Player player, int x, int y) {
        List<Oad2Tier> points = new ArrayList<>();
        for (ArmorItem.Type type : List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS)) {
            Oad2Tier tier = Oad2Items.TIERS.get(player.getItemBySlot(type.getSlot()).getItem());
            if (tier != null) {
                points.addAll(Collections.nCopies(tier.armorMaterial().defense().get(type) - ArmorMaterials.NETHERITE.defense().get(type), tier));
            }
        }
        for (int point = 0; point < points.size(); point += 2) {
            int xo = x + point / 2 * 8;
            Oad2Tier left = points.get(point);
            Oad2Tier right = point + 1 < points.size() ? points.get(point + 1) : null;
            if (left == right) {
                icon(graphics, left, 0, xo, y);
                continue;
            }
            if (right == null) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR_EMPTY, xo, y, 9, 9);
            } else {
                icon(graphics, right, 18, xo, y);
            }
            icon(graphics, left, 9, xo, y);
        }
    }

    private static void icon(GuiGraphics graphics, Oad2Tier tier, int column, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, ICONS, x, y, 27 * tier.ordinal() + column, 0, 9, 9, ICONS_WIDTH, 9);
    }

    /** Players can turn its overflow back on in its settings, and then it draws armor past 20 instead of OAD2. Versions before 5.3.3 always draw it. */
    public static boolean drawsOverflow() {
        return !HAS_OVERFLOW_SETTING || DetailArmorBar.getConfig().getOptions().toggleArmorOverflow;
    }

    private static boolean hasOverflowSetting() {
        try {
            DetailArmorBarConfig.Options.class.getField("toggleArmorOverflow");
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
