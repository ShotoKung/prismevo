package com.example.prismevo.client;

import com.example.prismevo.Adapt;
import com.example.prismevo.PrismEvo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** ผลึก 3D สามชั้นลอยรอบตัว ปลดล็อกทีละชั้นตามระดับวิวัฒน์ */
public class ShardLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEX = new ResourceLocation(PrismEvo.ID, "textures/entity/shard.png");
    private final ModelPart shard;

    public ShardLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("shard",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.ZERO);
        shard = LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("shard");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbAmount, float partial, float age, float yaw, float pitch) {
        ItemStack core = com.example.prismevo.Power.get(player);
        if (player.isInvisible() || !core.is(PrismEvo.CORE.get())) return;

        int layers = Math.min(3, 1 + Adapt.best(core, "defense", 4) / 2);
        float[][] color = {{0.3F, 0.9F, 1F}, {0.7F, 0.4F, 1F}, {1F, 0.8F, 0.3F}};
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEX));

        // ปีกผลึก กระพือช้า ๆ ใหญ่ขึ้นตามระดับ
        float flap = 25F + (float) Math.sin(age * 0.12F) * 15F;
        float size = 1F + Adapt.best(core, "defense", 4) * 0.12F;
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 6; i++) {
                pose.pushPose();
                pose.translate(side * 0.1F, 0.25F, 0.22F + i * 0.01F);
                pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
                pose.mulPose(Axis.ZP.rotationDegrees(side * (40F + i * 22F)));
                pose.translate(0F, -0.6F * size, 0F);
                pose.scale(0.8F, (2.4F - i * 0.25F) * size, 0.3F);
                shard.render(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY,
                        0.3F + i * 0.1F, 0.9F - i * 0.1F, 1F, 0.75F);
                pose.popPose();
            }
        }
        pose.popPose();

        for (int l = 0; l < layers; l++) {
            int count = 4 + l * 2;
            float speed = (l % 2 == 0 ? 2F : -1.5F);
            for (int i = 0; i < count; i++) {
                pose.pushPose();
                pose.translate(0F, 1.0F - l * 0.55F, 0F);
                pose.mulPose(Axis.YP.rotationDegrees(age * speed + i * 360F / count));
                pose.translate(0.7F + l * 0.2F, Math.sin((age + i * 10) * 0.1F) * 0.05F, 0F);
                pose.mulPose(Axis.ZP.rotationDegrees(20F));
                pose.mulPose(Axis.YP.rotationDegrees(45F));
                shard.render(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY,
                        color[l][0], color[l][1], color[l][2], 0.85F);
                pose.popPose();
            }
        }
    }
}
