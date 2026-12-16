package squidsword.oad2.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;

import java.util.List;

/**
 * Every tier's gear stats as the server fixed them at its start, sent during configuration so the client builds matching item components.
 * The synced config can't carry them, since it follows edits to the file that the server only applies on restart.
 */
public record GearSync(List<Oad2Tier.Stats> stats) implements CustomPacketPayload {

    public static final Type<GearSync> TYPE = new Type<>(Constants.id("gear"));
    public static final StreamCodec<ByteBuf, GearSync> CODEC = ByteBufCodecs.fromCodec(Oad2Tier.Stats.CODEC.listOf()).map(GearSync::new, GearSync::stats);

    public static GearSync current() {
        return new GearSync(Oad2Tier.allStats());
    }

    @Override
    public Type<GearSync> type() {
        return TYPE;
    }
}
