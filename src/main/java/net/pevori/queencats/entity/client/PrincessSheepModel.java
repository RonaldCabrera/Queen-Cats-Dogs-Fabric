package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessSheepEntity;

public class PrincessSheepModel extends GeoModel<PrincessSheepEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_sheep_children");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_sheep");

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "textures/entity/queen_sheep/humanoid_sheep.png");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(PrincessSheepEntity animatable) {
        return ANIMATION;
    }
}