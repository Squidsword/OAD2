package squidsword.oad2.research;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import squidsword.oad2.Constants;

/** The key that opens the Research Table anywhere, by running /research so the server keeps the say on whether it's unlocked. */
public final class ResearchKey {

    public static final ResourceLocation CATEGORY = Constants.id("main");
    public static final String NAME = "key.oad2.research";
    public static final int DEFAULT = InputConstants.KEY_R;

    public static void tick(Minecraft minecraft, KeyMapping key) {
        while (key.consumeClick()) {
            minecraft.player.connection.sendCommand("research");
        }
    }
}
