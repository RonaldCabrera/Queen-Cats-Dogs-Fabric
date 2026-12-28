package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessCatEntity;


public class PrincessCatModel extends GeoModel<PrincessCatEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cat_children");
    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cat");

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return renderState.getGeckolibData(PrincessCatRenderer.TEXTURE);
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getAnimationResource(PrincessCatEntity animatable) {
        return ANIMATION;
    }
}