package com.example.angelporcelainfly.client.model;

import com.example.angelporcelainfly.AngelPorcelainFlyMod;
import com.example.angelporcelainfly.entity.PorcelainAngelFlyEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AngelPorcelainFlyModel extends HierarchicalModel<PorcelainAngelFlyEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(AngelPorcelainFlyMod.MOD_ID, "porcelain_angel_fly"),
                    "main"
            );

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart halo;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightWingRoot;
    private final ModelPart rightWingOuter;
    private final ModelPart leftWingRoot;
    private final ModelPart leftWingOuter;

    public AngelPorcelainFlyModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.halo = this.head.getChild("halo");
        this.skirt = this.body.getChild("skirt");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightWingRoot = this.body.getChild("right_wing_root");
        this.rightWingOuter = this.rightWingRoot.getChild("right_wing_outer");
        this.leftWingRoot = this.body.getChild("left_wing_root");
        this.leftWingOuter = this.leftWingRoot.getChild("left_wing_outer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();

        PartDefinition body = partRoot.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(16, 16)
                        .addBox(-3.5F, -10.0F, -2.0F, 7.0F, 10.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -10.0F, 0.0F));

        head.addOrReplaceChild("halo",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-3.0F, -0.5F, -3.0F, 6.0F, 1.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -8.5F, 0.0F));

        body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-4.5F, 0.0F, -3.0F, 9.0F, 11.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-2.5F, -1.0F, -1.5F, 2.5F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.5F, -9.0F, 0.0F));

        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(40, 16).mirror()
                        .addBox(0.0F, -1.0F, -1.5F, 2.5F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.5F, -9.0F, 0.0F));

        // 右翼內段與外段（雙關節柔和振翅）
        PartDefinition rightWingRoot = body.addOrReplaceChild("right_wing_root",
                CubeListBuilder.create()
                        .texOffs(0, 50)
                        .addBox(-8.0F, -4.0F, 0.0F, 8.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.5F, -8.5F, 2.2F));

        rightWingRoot.addOrReplaceChild("right_wing_outer",
                CubeListBuilder.create()
                        .texOffs(18, 50)
                        .addBox(-9.0F, -3.0F, 0.0F, 9.0F, 11.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-8.0F, -0.5F, 0.0F));

        // 左翼內段與外段
        PartDefinition leftWingRoot = body.addOrReplaceChild("left_wing_root",
                CubeListBuilder.create()
                        .texOffs(0, 50).mirror()
                        .addBox(0.0F, -4.0F, 0.0F, 8.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(1.5F, -8.5F, 2.2F));

        leftWingRoot.addOrReplaceChild("left_wing_outer",
                CubeListBuilder.create()
                        .texOffs(18, 50).mirror()
                        .addBox(0.0F, -3.0F, 0.0F, 9.0F, 11.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(8.0F, -0.5F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(
            PorcelainAngelFlyEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float partialTick = ageInTicks - entity.tickCount;
        float flapTime = entity.getInterpolatedFlapTime(partialTick);
        float forwardTilt = entity.getInterpolatedForwardTilt(partialTick);

        // 懸停上下輕盈浮動
        float hoverBob = Mth.sin(ageInTicks * 0.11F) * 0.9F;
        this.body.y = 12.0F + hoverBob;

        // 飛行前傾姿態（頭部適度回正保持凝視前方）
        this.body.xRot = forwardTilt;
        this.head.xRot = (headPitch * Mth.DEG_TO_RAD) - forwardTilt * 0.72F;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        // 光環緩慢旋轉與微浮
        this.halo.yRot = ageInTicks * 0.04F;
        this.halo.y = -8.5F + Mth.cos(ageInTicks * 0.11F) * 0.25F;

        // 雙關節翅膀擺動：內翼主導前後/上下拍動，外翼略微延遲形成羽翼波浪感
        float primaryFlap = Mth.sin(flapTime);
        float secondaryFlap = Mth.sin(flapTime - 0.65F);

        this.rightWingRoot.yRot = 0.34F + primaryFlap * 0.42F;
        this.rightWingRoot.zRot = -0.14F + Mth.cos(flapTime) * 0.16F;
        this.rightWingOuter.yRot = 0.18F + secondaryFlap * 0.34F;

        this.leftWingRoot.yRot = -0.34F - primaryFlap * 0.42F;
        this.leftWingRoot.zRot = 0.14F - Mth.cos(flapTime) * 0.16F;
        this.leftWingOuter.yRot = -0.18F - secondaryFlap * 0.34F;

        // 長裙與雙臂隨氣流向後微擺
        this.skirt.xRot = 0.08F + forwardTilt * 0.35F + Mth.sin(ageInTicks * 0.14F) * 0.04F;
        this.rightArm.xRot = 0.14F + forwardTilt * 0.45F + Mth.sin(ageInTicks * 0.1F) * 0.05F;
        this.rightArm.zRot = 0.16F;
        this.leftArm.xRot = 0.14F + forwardTilt * 0.45F - Mth.sin(ageInTicks * 0.1F) * 0.05F;
        this.leftArm.zRot = -0.16F;
    }
}
