package squidsword.oad2.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPickItemPacket;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Torchbearer;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Nullable
    public LocalPlayer player;
    @Shadow
    @Nullable
    public HitResult hitResult;

    /** Torchbearer: a middle-click on a block asks the server for a torch instead of picking the block. */
    @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void oad2$torchbearer(CallbackInfo ci) {
        if (player != null && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK && Torchbearer.wouldPick(player)) {
            player.connection.send(new ServerboundPickItemPacket(Torchbearer.PICK_SLOT));
            ci.cancel();
        }
    }
}
