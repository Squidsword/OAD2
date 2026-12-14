package squidsword.oad2.veins;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

/** A random number made once per world and saved with it, so vein layouts can't be worked out from the seed alone. */
public final class VeinSalt extends SavedData {

    public static final String NAME = "oad2_vein_salt";
    public static final SavedData.Factory<VeinSalt> FACTORY = new SavedData.Factory<>(VeinSalt::create, (tag, registries) -> new VeinSalt(tag.getLong("salt")), null);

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

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("salt", salt);
        return tag;
    }
}
