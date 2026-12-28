package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessDogEntity;

public class PrincessDogModel extends GeoModel<PrincessDogEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_dog_children");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_dog");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in PrincessDogRenderer.addRenderData
        return renderState.getGeckolibData(PrincessDogRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(PrincessDogEntity animatable) {
        return ANIMATION;
    }
}