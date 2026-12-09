package com.nightvein.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nightvein.Nightvein;
import com.nightvein.entity.Werewolf;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** A head taller than a man, hunched into a fur-covered humanoid shape, with eyes that catch the moon. */
public class WerewolfRenderer extends HumanoidMobRenderer<Werewolf, HumanoidModel<Werewolf>> {
    private static final ResourceLocation TEXTURE = Nightvein.id("textures/entity/werewolf.png");
    private static final ResourceLocation EYES = Nightvein.id("textures/entity/werewolf_eyes.png");

    public WerewolfRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.6f);
        addLayer(new Eyes(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Werewolf entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(Werewolf entity, PoseStack pose, float partialTick) {
        pose.scale(1.15f, 1.15f, 1.15f);
    }

    private static final class Eyes extends RenderLayer<Werewolf, HumanoidModel<Werewolf>> {
        Eyes(RenderLayerParent<Werewolf, HumanoidModel<Werewolf>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Werewolf e, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (e.isInvisible()) return;
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(EYES)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }
}
