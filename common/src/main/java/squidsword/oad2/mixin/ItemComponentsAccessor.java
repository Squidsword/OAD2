package squidsword.oad2.mixin;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface ItemComponentsAccessor {

    @Mutable
    @Accessor("components")
    void oad2$setComponents(DataComponentMap components);
}
