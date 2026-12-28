package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessCowEntity;

public class PrincessCowModel extends GeoModel<PrincessCowEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cow_children");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cow");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in PrincessCowRenderer.addRenderData
        return renderState.getGeckolibData(PrincessCowRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(PrincessCowEntity animatable) {
        return ANIMATION;
    }
}