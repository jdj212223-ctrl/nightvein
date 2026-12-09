package com.nightvein.client.render;

import com.nightvein.Nightvein;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Pillager;

/** The pillager's model and poses (crossbow for hunters, raised arm for the captain's stake), in a hunter's greatcoat. */
public class VampireHunterRenderer extends PillagerRenderer {
    private static final ResourceLocation TEXTURE = Nightvein.id("textures/entity/vampire_hunter.png");
    private static final ResourceLocation CAPTAIN = Nightvein.id("textures/entity/hunter_captain.png");

    public VampireHunterRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(Pillager entity) {
        return entity instanceof com.nightvein.entity.HunterCaptain ? CAPTAIN : TEXTURE;
    }
}
