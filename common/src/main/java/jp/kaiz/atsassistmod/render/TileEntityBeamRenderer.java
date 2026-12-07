package jp.kaiz.atsassistmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 1.7.10 beam over ATSAssistMod blocks while the player holds RTM's crowbar: a 0.3 wide translucent column
 * (RGBA 0, 190, 246, 32, beacon beam texture, no lighting / culling / depth writes, full brightness) from the block up
 * to 256 blocks above the camera (1.7.10 used 256 - the camera relative y as the height).
 */
@Environment(EnvType.CLIENT)
public class TileEntityBeamRenderer implements BlockEntityRenderer<TileEntityCustom> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");

    @Override
    public void render(TileEntityCustom tileEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (tileEntity.isRenderBeam()) {
            double y = tileEntity.getBlockPos().getY() - Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y;
            VertexConsumer vc = buffers.getBuffer(RenderType.beaconBeam(TEXTURE, true));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f m = pose.pose();
            Matrix3f n = pose.normal();

            float d7 = 0.5F - 0.15F;
            float d9 = 0.5F + 0.15F;
            float d23 = (float) (256.0D - y);
            float d25 = 0.0F;
            float d27 = 1.0F;
            float d28 = -1.0F;
            float d29 = 256.0F + d28;

            vertex(vc, m, n, d7, d23, d9, d27, d29);
            vertex(vc, m, n, d7, 0, d9, d27, d28);
            vertex(vc, m, n, d9, 0, d9, d25, d28);
            vertex(vc, m, n, d9, d23, d9, d25, d29);
            vertex(vc, m, n, d7, d23, d7, d27, d29);
            vertex(vc, m, n, d7, 0, d7, d27, d28);
            vertex(vc, m, n, d9, 0, d7, d25, d28);
            vertex(vc, m, n, d9, d23, d7, d25, d29);
            vertex(vc, m, n, d9, d23, d9, d27, d29);
            vertex(vc, m, n, d9, 0, d9, d27, d28);
            vertex(vc, m, n, d9, 0, d7, d25, d28);
            vertex(vc, m, n, d9, d23, d7, d25, d29);
            vertex(vc, m, n, d7, d23, d7, d27, d29);
            vertex(vc, m, n, d7, 0, d7, d27, d28);
            vertex(vc, m, n, d7, 0, d9, d25, d28);
            vertex(vc, m, n, d7, d23, d9, d25, d29);
        }
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v) {
        vc.vertex(m, x, y, z).color(0, 190, 246, 32).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880)
                .normal(n, 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityCustom blockEntity) {
        return true; // 1.7.10 INFINITE_EXTENT_AABB
    }

    @Override
    public int getViewDistance() {
        return 256; // 1.7.10 getMaxRenderDistanceSquared 65536
    }
}
