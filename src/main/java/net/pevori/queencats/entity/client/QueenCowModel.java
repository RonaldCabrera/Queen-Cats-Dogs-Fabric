package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenCowEntity;

public class QueenCowModel extends GeoModel<QueenCowEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cow");
    private static final Identifier ARMOR_MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cow_armor");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cow");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(QueenCowRenderer.ARMORED, false) ? ARMOR_MODEL : MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in QueenCowRenderer.addRenderData
        return renderState.getGeckolibData(QueenCowRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(QueenCowEntity animatable) {
        return ANIMATION;
    }
}