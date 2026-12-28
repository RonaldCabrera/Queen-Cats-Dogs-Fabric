package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenBunnyEntity;

public class QueenBunnyModel extends GeoModel<QueenBunnyEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_bunny");
    private static final Identifier ARMOR_MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_bunny_armor");

    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_bunny");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(QueenBunnyRenderer.ARMORED, false) ? ARMOR_MODEL : MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in QueenBunnyRenderer.addRenderData
        return renderState.getGeckolibData(QueenBunnyRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(QueenBunnyEntity animatable) {
        return ANIMATION;
    }
}