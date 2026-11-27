package squidsword.oad2;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAssets;

public enum Oad2Tier {
    PURPLE_SAPPHIRE("purple_sapphire", 46, 3, 0, 35, UniformInt.of(4, 8)),
    BLACK_OPAL("black_opal", 64, 4, 0, 15, UniformInt.of(5, 9)),
    MYTHRIL("mythril", 90, 5, 0.05F, 20, UniformInt.of(6, 10)),
    AETHERIUM("aetherium", 128, 6, 0.1F, 18, UniformInt.of(7, 11)),
    EMPYRIUM("empyrium", 180, 7, 0.15F, 15, UniformInt.of(8, 12)),
    ETERNIUM("eternium", 256, 8, 0.2F, 25, UniformInt.of(9, 13));

    private final String id;
    private final ArmorMaterial armorMaterial;
    private final IntProvider oreExperience;

    Oad2Tier(String id, int armorDurability, float toughness, float knockbackResistance, int enchantability, IntProvider oreExperience) {
        this.id = id;
        this.oreExperience = oreExperience;
        this.armorMaterial = new ArmorMaterial(
                armorDurability,
                ArmorMaterials.DIAMOND.defense(),
                enchantability,
                SoundEvents.ARMOR_EQUIP_DIAMOND,
                toughness,
                knockbackResistance,
                TagKey.create(Registries.ITEM, Constants.id("repairs_" + id + "_armor")),
                ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id(id)));
    }

    public String id() {
        return id;
    }

    public ArmorMaterial armorMaterial() {
        return armorMaterial;
    }

    public IntProvider oreExperience() {
        return oreExperience;
    }
}
