package net.cu5tmtp.woa.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.cu5tmtp.woa.entity.AnimatedBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class AnimatedBlockModel<T extends AnimatedBlockEntity> extends EntityModel<T> {
    public static final int LEG_COUNT = 8;

    private static final float HIP_X = 6.0f;
    private static final float HIP_Y = 6.5f;
    private static final float[] HIP_Z = {-5.5f, -2.0f, 2.0f, 5.5f};
    private static final float[] SPREAD = {-0.95f, -0.32f, 0.38f, 1.0f};
    private static final float[] LENGTH_SCALE = {1.1f, 1.0f, 0.92f, 1.05f};

    private static final float FEMUR_LENGTH = 10.0f;
    private static final float TIBIA_LENGTH = 13.0f;
    private static final float FOOT_REACH = 12.0f;

    private static final float STEP_RATE = 3.0f;
    private static final float STRIDE = 4.0f * Mth.PI / STEP_RATE;
    private static final float STEP_HEIGHT = 3.5f;
    private static final float WAVE = 0.35f;
    private static final float WALK_BLEND = 6.0f;

    private final ModelPart[] femurs = new ModelPart[LEG_COUNT];
    private final ModelPart[] tibias = new ModelPart[LEG_COUNT];

    public AnimatedBlockModel(ModelPart root) {
        for (int i = 0; i < LEG_COUNT; i++) {
            this.femurs[i] = root.getChild("leg" + i);
            this.tibias[i] = this.femurs[i].getChild("tibia");
        }
    }

    public ModelPart getFemur(int leg) {
        return this.femurs[leg];
    }

    public ModelPart getTibia(int leg) {
        return this.tibias[leg];
    }

    public static float getFemurLength(int leg) {
        return FEMUR_LENGTH * LENGTH_SCALE[pairOf(leg)];
    }

    public static float getTibiaLength(int leg) {
        return TIBIA_LENGTH * LENGTH_SCALE[pairOf(leg)];
    }

    private static boolean isLeft(int leg) {
        return leg % 2 == 0;
    }

    private static int pairOf(int leg) {
        return leg / 2;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        for (int i = 0; i < LEG_COUNT; i++) {
            float side = isLeft(i) ? -1.0f : 1.0f;

            PartDefinition femur = partdefinition.addOrReplaceChild("leg" + i, CubeListBuilder.create(),
                    PartPose.offset(side * HIP_X, HIP_Y, HIP_Z[pairOf(i)]));
            femur.addOrReplaceChild("tibia", CubeListBuilder.create(),
                    PartPose.offset(0.0f, 0.0f, getFemurLength(i)));
        }

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount * WALK_BLEND, 0.0f, 1.0f);

        for (int i = 0; i < LEG_COUNT; i++) {
            boolean isLeft = isLeft(i);
            int pair = pairOf(i);
            float side = isLeft ? -1.0f : 1.0f;
            float reach = FOOT_REACH * LENGTH_SCALE[pair];

            float hipX = side * HIP_X;
            float hipZ = HIP_Z[pair];

            float footX = hipX + side * Mth.cos(SPREAD[pair]) * reach;
            float footY = 0.0f;
            float footZ = hipZ + Mth.sin(SPREAD[pair]) * reach;

            float group = ((pair + (isLeft ? 0 : 1)) % 2) * Mth.PI;
            float cycle = Mth.positiveModulo(limbSwing * STEP_RATE + group + pair * WAVE, Mth.TWO_PI) / Mth.TWO_PI;

            float forward;
            float lift;
            if (cycle < 0.5f) {
                forward = (0.5f - cycle * 2.0f) * STRIDE;
                lift = 0.0f;
            } else {
                float t = (cycle - 0.5f) * 2.0f;
                forward = (t * t * (3.0f - 2.0f * t) - 0.5f) * STRIDE;
                lift = Mth.sin(t * Mth.PI) * STEP_HEIGHT;
            }

            footZ -= forward * walk;
            footY += lift * walk;

            solveLeg(i, footX - hipX, footY - HIP_Y, footZ - hipZ);
        }
    }

    private void solveLeg(int leg, float dx, float dy, float dz) {
        float femur = getFemurLength(leg);
        float tibia = getTibiaLength(leg);

        float horizontal = Mth.sqrt(dx * dx + dz * dz);
        float dist = Mth.clamp(Mth.sqrt(horizontal * horizontal + dy * dy),
                Math.abs(femur - tibia) + 0.01f, femur + tibia - 0.01f);

        float toFoot = (float) Mth.atan2(dy, horizontal);
        float hipBend = acos((femur * femur + dist * dist - tibia * tibia) / (2.0f * femur * dist));
        float knee = acos((femur * femur + tibia * tibia - dist * dist) / (2.0f * femur * tibia));

        this.femurs[leg].yRot = (float) Mth.atan2(dx, dz);
        this.femurs[leg].xRot = -(toFoot + hipBend);
        this.femurs[leg].zRot = 0.0f;
        this.tibias[leg].xRot = Mth.PI - knee;
    }

    private static float acos(float cos) {
        return (float) Math.acos(Mth.clamp(cos, -1.0f, 1.0f));
    }

    @Override
    public void renderToBuffer(PoseStack pPoseStack, VertexConsumer pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha) {

    }
}
