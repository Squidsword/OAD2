package squidsword.oad2.registry;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;

import java.util.function.BiConsumer;

public final class Oad2CreativeTabs {

    public static void register(BiConsumer<ResourceLocation, CreativeModeTab> registrar) {
        registrar.accept(Constants.id("main"), Services.PLATFORM.creativeTabBuilder()
                .title(Component.translatable("itemGroup.oad2"))
                .icon(() -> new ItemStack(Oad2Items.MATERIALS.get(Oad2Tier.ETERNIUM)))
                .displayItems((parameters, output) -> Oad2Items.ALL.forEach(output::accept))
                .build());
    }
}
