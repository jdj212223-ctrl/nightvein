package com.nightvein.client.render;

import com.nightvein.Nightvein;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Pillager;

/** The pillager's model and crossbow pose, in a hunter's greatcoat. */
public class VampireHunterRenderer extends PillagerRenderer {
    private static final ResourceLocation TEXTURE = Nightvein.id("textures/entity/vampire_hunter.png");

    public VampireHunterRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(Pillager entity) {
        return TEXTURE;
    }
}
