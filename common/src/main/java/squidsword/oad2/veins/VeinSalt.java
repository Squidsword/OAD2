package squidsword.oad2.veins;

import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import squidsword.oad2.Constants;

/** A random number made once per world and saved with it, so vein layouts can't be worked out from the seed alone. */
public final class VeinSalt extends SavedData {

    public static final SavedDataType<VeinSalt> TYPE = new SavedDataType<>(Constants.id("vein_salt"), VeinSalt::create,
            Codec.LONG.fieldOf("salt").xmap(VeinSalt::new, VeinSalt::salt).codec(), null);

    private final long salt;

    private VeinSalt(long salt) {
        this.salt = salt;
    }

    private static VeinSalt create() {
        VeinSalt created = new VeinSalt(RandomSource.create().nextLong());
        created.setDirty();
        return created;
    }

    public long salt() {
        return salt;
    }
}
