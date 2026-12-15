package net.cu5tmtp.woa.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.cu5tmtp.woa.WandOfAwakening;
import net.cu5tmtp.woa.client.model.AnimatedBlockModel;
import net.cu5tmtp.woa.entity.AnimatedBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class AnimatedBlockRenderer extends EntityRenderer<AnimatedBlockEntity> {

    public static final ModelLayerLocation ANIMATED_BLOCK_LAYER = new ModelLayerLocation(
            WandOfAwakening.id("animated_block"), "main");

    private final AnimatedBlockModel<AnimatedBlockEntity> model;

    public AnimatedBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new AnimatedBlockModel<>(context.bakeLayer(ANIMATED_BLOCK_LAYER));
    }

    @Override
    public void render(AnimatedBlockEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockState blockState = entity.getBlockState();
        if (blockState == null || blockState.isAir()) return;

        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);

        poseStack.pushPose();

        float bodyYaw = Mth.lerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));

        if (entity.deathTime > 0) {
            float fall = Mth.sqrt((entity.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(Math.min(fall, 1.0F) * DEATH_FLIP_DEGREES));
        }

        poseStack.pushPose();
        poseStack.translate(-0.5, 0.375, -0.5);
        blockRenderer.renderSingleBlock(blockState, poseStack, buffer, packedLight, overlay, ModelData.EMPTY, null);
        poseStack.popPose();

        float walkAnimPos = entity.walkAnimation.position(partialTicks);
        float walkAnimSpeed = entity.walkAnimation.speed(partialTicks);

        this.model.setupAnim(entity, walkAnimPos, walkAnimSpeed, entity.tickCount + partialTicks, 0, 0);

        LegPaint paint = legPaint(blockRenderer.getBlockModel(blockState).getParticleIcon(), buffer, packedLight, overlay);

        for (int i = 0; i < AnimatedBlockModel.LEG_COUNT; i++) {
            poseStack.pushPose();

            this.model.getFemur(i).translateAndRotate(poseStack);
            renderLegSegment(poseStack, paint, AnimatedBlockModel.getFemurLength(i), FEMUR_HIP_RADIUS, JOINT_RADIUS);

            this.model.getTibia(i).translateAndRotate(poseStack);
            renderLegSegment(poseStack, paint, AnimatedBlockModel.getTibiaLength(i), JOINT_RADIUS, FOOT_RADIUS);

            poseStack.popPose();
        }

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static final float DEATH_FLIP_DEGREES = 90.0F;

    @SuppressWarnings("removal")
    private static final ResourceLocation PLAIN_LEG_TEXTURE = new ResourceLocation("minecraft", "textures/misc/white.png");
    private static final int PLAIN_LEG_GREY = 150;

    private record LegPaint(VertexConsumer consumer, float u, float v, int shade, int light, int overlay) {
    }

    private static LegPaint legPaint(TextureAtlasSprite sprite, MultiBufferSource buffer, int light, int overlay) {
        SpriteContents contents = sprite.contents();
        int width = contents.width();
        int height = contents.height();

        if (contents.isTransparent(0, width / 2, height / 2)) {
            return new LegPaint(buffer.getBuffer(RenderType.entityCutout(PLAIN_LEG_TEXTURE)),
                    0.5f, 0.5f, PLAIN_LEG_GREY, light, overlay);
        }

        return new LegPaint(buffer.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS)),
                texelCentre(sprite.getU0(), sprite.getU1(), width),
                texelCentre(sprite.getV0(), sprite.getV1(), height),
                255, light, overlay);
    }

    private static float texelCentre(float min, float max, int size) {
        return min + (max - min) * (size / 2 + 0.5f) / size;
    }

    private static final float FEMUR_HIP_RADIUS = 0.7f;
    private static final float JOINT_RADIUS = 0.55f;
    private static final float FOOT_RADIUS = 0.2f;

    private void renderLegSegment(PoseStack poseStack, LegPaint paint, float lengthPx, float startRadiusPx, float endRadiusPx) {
        float a = startRadiusPx / 16.0f;
        float b = endRadiusPx / 16.0f;
        float z0 = -a;
        float z1 = lengthPx / 16.0f;

        renderFace(poseStack, paint, b, -b, z1,  a, -a, z0,  a, a, z0,  b, b, z1,  1, 0, 0);
        renderFace(poseStack, paint, -a, -a, z0,  -b, -b, z1,  -b, b, z1,  -a, a, z0,  -1, 0, 0);
        renderFace(poseStack, paint, -b, b, z1,  b, b, z1,  a, a, z0,  -a, a, z0,  0, 1, 0);
        renderFace(poseStack, paint, -a, -a, z0,  a, -a, z0,  b, -b, z1,  -b, -b, z1,  0, -1, 0);
        renderFace(poseStack, paint, -b, -b, z1,  b, -b, z1,  b, b, z1,  -b, b, z1,  0, 0, 1);
        renderFace(poseStack, paint, a, -a, z0,  -a, -a, z0,  -a, a, z0,  a, a, z0,  0, 0, -1);
    }

    private void renderFace(PoseStack poseStack, LegPaint paint,
                            float x1, float y1, float z1, float x2, float y2, float z2,
                            float x3, float y3, float z3, float x4, float y4, float z4,
                            float nx, float ny, float nz) {
        Matrix4f p = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        renderVertex(paint, p, n, x1, y1, z1, nx, ny, nz);
        renderVertex(paint, p, n, x2, y2, z2, nx, ny, nz);
        renderVertex(paint, p, n, x3, y3, z3, nx, ny, nz);
        renderVertex(paint, p, n, x4, y4, z4, nx, ny, nz);
    }

    private void renderVertex(LegPaint paint, Matrix4f p, Matrix3f n, float x, float y, float z, float nx, float ny, float nz) {
        paint.consumer().vertex(p, x, y, z)
                .color(paint.shade(), paint.shade(), paint.shade(), 255)
                .uv(paint.u(), paint.v())
                .overlayCoords(paint.overlay())
                .uv2(paint.light())
                .normal(n, nx, ny, nz)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(AnimatedBlockEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}