package squidsword.oad2.research;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The guide's and tutorial's recipe pictures match the generated recipe files. */
class ResearchPictureTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    @Test
    void researchTableGridMatchesItsRecipe() {
        assertEquals(shaped("research_table"), ResearchPicture.researchTable());
    }

    @Test
    void templateGridsMatchTheirRecipes() {
        for (Oad2Tier tier : Oad2Tier.values()) {
            assertEquals(shaped(tier.id() + "_upgrade_smithing_template"), ResearchPicture.template(tier));
            assertEquals(shaped(tier.id() + "_upgrade_smithing_template_copy"), ResearchPicture.templateCopy(tier));
        }
    }

    @Test
    void smithingRowsMatchTheirRecipes() {
        for (Oad2Tier tier : Oad2Tier.values()) {
            JsonObject recipe = recipe(tier.id() + "_pickaxe_smithing");
            assertEquals(new ResearchPicture.Smithing(ingredient(recipe.get("template").getAsString()), ingredient(recipe.get("base").getAsString()),
                    ingredient(recipe.get("addition").getAsString()), Identifier.parse(recipe.getAsJsonObject("result").get("id").getAsString())),
                    ResearchPicture.smithing(tier, "pickaxe"));
        }
    }

    /** A shaped recipe as a grid, each key swapped for its item. */
    private static ResearchPicture.Grid shaped(String name) {
        JsonObject recipe = recipe(name);
        List<Identifier> slots = new ArrayList<>();
        for (var row : recipe.getAsJsonArray("pattern")) {
            for (char key : row.getAsString().toCharArray()) {
                slots.add(ingredient(recipe.getAsJsonObject("key").get(String.valueOf(key)).getAsString()));
            }
        }
        JsonObject result = recipe.getAsJsonObject("result");
        return new ResearchPicture.Grid(slots, new ResearchPicture.Slot(Identifier.parse(result.get("id").getAsString()),
                result.has("count") ? result.get("count").getAsInt() : 1));
    }

    /** An item, or the only item in a tag. */
    private static Identifier ingredient(String ingredient) {
        if (!ingredient.startsWith("#")) {
            return Identifier.parse(ingredient);
        }
        Identifier tag = Identifier.parse(ingredient.substring(1));
        var values = read("data/" + tag.getNamespace() + "/tags/item/" + tag.getPath() + ".json").getAsJsonArray("values");
        assertEquals(1, values.size(), ingredient);
        return Identifier.parse(values.get(0).getAsString());
    }

    private static JsonObject recipe(String name) {
        return read("data/oad2/recipe/" + name + ".json");
    }

    private static JsonObject read(String path) {
        return JsonParser.parseReader(new InputStreamReader(ResearchPictureTest.class.getClassLoader().getResourceAsStream(path))).getAsJsonObject();
    }
}
