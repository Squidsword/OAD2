package squidsword.oad2.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;

import java.util.List;

/** A picture under tutorial or guide text, drawn with real item icons. The recipes here are checked against the generated recipe files. */
sealed interface ResearchPicture {

    Glyph PLUS = new Glyph("+");
    Glyph ARROW = new Glyph("→");

    /** Slots and glyphs side by side. */
    record Row(List<Cell> cells) implements ResearchPicture {
    }

    /** A 3×3 crafting grid, row by row, then an arrow and the result. */
    record Grid(List<ResourceLocation> slots, Slot result) implements ResearchPicture {
    }

    /** A smithing table's template, base and addition, then an arrow and the result. */
    record Smithing(ResourceLocation template, ResourceLocation base, ResourceLocation addition, ResourceLocation result) implements ResearchPicture {

        Row row() {
            return new Row(List.of(new Slot(template, 1), new Slot(base, 1), new Slot(addition, 1), ARROW, new Slot(result, 1)));
        }
    }

    sealed interface Cell {
    }

    record Slot(ResourceLocation item, int count) implements Cell {
    }

    record Glyph(String text) implements Cell {
    }

    static Row row(Cell... cells) {
        return new Row(List.of(cells));
    }

    static Slot slot(Item item, int count) {
        return new Slot(BuiltInRegistries.ITEM.getKey(item), count);
    }

    static Grid researchTable() {
        ResourceLocation book = vanilla("book");
        ResourceLocation diamond = vanilla("diamond");
        ResourceLocation deepslate = vanilla("cobbled_deepslate");
        return new Grid(List.of(book, book, book, diamond, vanilla("crafting_table"), diamond, deepslate, deepslate, deepslate),
                new Slot(Constants.id("research_table"), 1));
    }

    static Grid template(Oad2Tier tier) {
        ResourceLocation gem = gem(tier);
        ResourceLocation previous = tier.previous().map(ResearchPicture::templateId).orElse(vanilla("netherite_upgrade_smithing_template"));
        return new Grid(List.of(gem, previous, gem, gem, vanilla("cobbled_deepslate"), gem, gem, gem, gem), new Slot(templateId(tier), 2));
    }

    static Smithing smithing(Oad2Tier tier, String piece) {
        ResourceLocation base = tier.previous().map(previous -> Constants.id(previous.id() + "_" + piece)).orElse(vanilla("netherite_" + piece));
        return new Smithing(templateId(tier), base, gem(tier), Constants.id(tier.id() + "_" + piece));
    }

    static ResourceLocation gem(Oad2Tier tier) {
        return Constants.id(tier.id());
    }


    private static ResourceLocation templateId(Oad2Tier tier) {
        return Constants.id(tier.id() + "_upgrade_smithing_template");
    }

    private static ResourceLocation vanilla(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
}
