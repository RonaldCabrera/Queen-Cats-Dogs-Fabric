package net.pevori.queencats.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenSheepEntity;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class QueenSheepRenderer extends GeoEntityRenderer<QueenSheepEntity> {
    private static final Identifier TEXTURE = new Identifier(QueenCats.MOD_ID, "textures/entity/queen_sheep/humanoid_sheep.png");

    public QueenSheepRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new QueenSheepModel());
        addLayer(new QueenSheepWoolLayer(this));
    }

    @Override
    public Identifier getTextureLocation(QueenSheepEntity instance) {
        return TEXTURE;
    }
}
