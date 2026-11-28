package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import squidsword.oad2.research.Foresight;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    private EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    /** Foresight: the hovered option's tooltip names a second enchantment under vanilla's clue. */
    @ModifyArg(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setComponentTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"), index = 1)
    private List<Component> oad2$foresight(List<Component> texts, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
        Foresight.Clues clues = (Foresight.Clues) menu;
        for (int option = 0; option < 3; option++) {
            if (!isHovering(60, 14 + 19 * option, 108, 17, mouseX, mouseY) || clues.oad2$secondClue(option) < 0) {
                continue;
            }
            int level = clues.oad2$secondLevel(option);
            return minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(clues.oad2$secondClue(option)).map(enchantment -> {
                List<Component> withSecond = new ArrayList<>(texts);
                withSecond.add(1, Component.translatable("container.enchant.clue", Enchantment.getFullname(enchantment, level)).withStyle(ChatFormatting.WHITE));
                return withSecond;
            }).orElse(texts);
        }
        return texts;
    }
}
