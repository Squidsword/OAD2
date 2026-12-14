package squidsword.oad2;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.research.Skyborne;

/** OAD2 armor. The Elytra hooks are NeoForge's IItemExtension methods; Fabric glides through EntityElytraEvents instead. */
public class Oad2ArmorItem extends ArmorItem {

    public Oad2ArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return Skyborne.canGlide(stack);
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        return Skyborne.flightTick(stack, entity, flightTicks);
    }
}
