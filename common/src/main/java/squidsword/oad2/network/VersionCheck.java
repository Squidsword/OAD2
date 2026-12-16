package squidsword.oad2.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import squidsword.oad2.Constants;
import squidsword.oad2.platform.Services;

import java.util.Locale;

/**
 * Turns away clients on another OAD2 version, whose research buttons wouldn't line up with the server's. The channel is named after the
 * version, so the server only has to ask whether the client knows it. Clients from before this check know no such channel at all.
 */
public record VersionCheck() implements CustomPacketPayload {

    public static final String VERSION = Services.PLATFORM.modVersion();
    public static final Type<VersionCheck> TYPE = new Type<>(Constants.id("version/" + VERSION.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_")));
    public static final StreamCodec<FriendlyByteBuf, VersionCheck> CODEC = StreamCodec.unit(new VersionCheck());

    /** Plain text, since the outdated client is the one without this message in its lang file. */
    public static Component outdated() {
        return Component.literal("This server runs OAD2 " + VERSION + ". Update OAD2 to that version to join.");
    }

    @Override
    public Type<VersionCheck> type() {
        return TYPE;
    }
}
