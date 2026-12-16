package squidsword.oad2.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.SignatureCollection;

@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {

    /** Harvest: farmland remembers the tiller's Growth Speed, from research capped at an OAD2 hoe's tier times their Signature Collection. Wellspring: it starts and stays hydrated. */
    @Inject(method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void oad2$rememberSoil(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (level.isClientSide() || player == null || !cir.getReturnValue().consumesAction() || !level.getBlockState(pos).is(Blocks.FARMLAND)) {
            return;
        }
        ItemStack hoe = context.getItemInHand();
        Oad2Tier tier = Oad2Items.TIERS.get(hoe.getItem());
        double harvest = tier != null && hoe.is(ItemTags.HOES) ? Services.PLATFORM.getResearch(player).value(ResearchUpgrade.CROP_HARVEST, 0, tier) : 0;
        float bonus = (float) (((1 + harvest / 100) * SignatureCollection.multiplier(player) - 1) * 100);
        Services.PLATFORM.setSoilBonus(level, pos, bonus);
        boolean hydrated = ResearchUpgrade.WELLSPRING.isActive(player);
        Services.PLATFORM.setHydrated(level, pos, hydrated);
        if (hydrated) {
            level.setBlock(pos, level.getBlockState(pos).setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
        }
    }
}
