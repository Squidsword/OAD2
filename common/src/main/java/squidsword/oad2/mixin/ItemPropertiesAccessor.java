package squidsword.oad2.mixin;

import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.Properties.class)
public interface ItemPropertiesAccessor {

    @Accessor("componentInitializer")
    DataComponentInitializers.Initializer<Item> oad2$componentInitializer();

    @Accessor("componentInitializer")
    void oad2$setComponentInitializer(DataComponentInitializers.Initializer<Item> initializer);
}
