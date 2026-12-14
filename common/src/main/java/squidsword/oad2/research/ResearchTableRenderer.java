package squidsword.oad2.research;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.util.Mth;
import squidsword.oad2.Constants;

public class ResearchTableRenderer implements BlockEntityRenderer<ResearchTableBlockEntity> {

    public static final Material BOOK_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, Constants.id("entity/research_table_book"));
    private final BookModel bookModel;

    public ResearchTableRenderer(BlockEntityRendererProvider.Context context) {
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public void render(ResearchTableBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        float time = blockEntity.time + partialTicks;
        float open = Mth.lerp(partialTicks, blockEntity.oOpen, blockEntity.open);
        float yRot = ResearchTableBlockEntity.rotLerpRad(partialTicks, blockEntity.oRot, blockEntity.rot);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.85F + Mth.sin(time * 0.05F) * 0.01F, 0.5F);
        poseStack.mulPose(Axis.YP.rotation(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(80.0F));
        bookModel.setupAnim(time, 0.1F, 0.9F, open);
        bookModel.render(poseStack, BOOK_TEXTURE.buffer(buffers, RenderType::entitySolid), light, overlay, -1);
        poseStack.popPose();
    }
}
