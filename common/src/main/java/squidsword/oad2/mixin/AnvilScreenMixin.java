package squidsword.oad2.mixin;

import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import squidsword.oad2.research.Limitless;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {

    private AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component title, Identifier background) {
        super(menu, inventory, title, background);
    }

    /** Limitless: show the real cost instead of "Too Expensive!". */
    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 40))
    private int oad2$limitless(int cap) {
        return Limitless.uncapped(minecraft.player, menu.getSlot(0).getItem()) ? Integer.MAX_VALUE : cap;
    }
}
