package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenDogEntity;

public class QueenDogModel extends GeoModel<QueenDogEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_dog");
    private static final Identifier ARMOR_MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_dog_armor");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_dog");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(QueenDogRenderer.ARMORED, false) ? ARMOR_MODEL : MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in QueenDogRenderer.addRenderData
        return renderState.getGeckolibData(QueenDogRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(QueenDogEntity animatable) {
        return ANIMATION;
    }
}