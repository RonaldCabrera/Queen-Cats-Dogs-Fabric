package net.pevori.queencats.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessSheepEntity;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class PrincessSheepRenderer extends GeoEntityRenderer<PrincessSheepEntity> {
    private static final Identifier TEXTURE = new Identifier(QueenCats.MOD_ID, "textures/entity/queen_sheep/humanoid_sheep.png");

    public PrincessSheepRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new PrincessSheepModel());
        addLayer(new PrincessSheepWoolLayer(this));
    }

    @Override
    public Identifier getTextureLocation(PrincessSheepEntity instance) {
        return TEXTURE;
    }
}