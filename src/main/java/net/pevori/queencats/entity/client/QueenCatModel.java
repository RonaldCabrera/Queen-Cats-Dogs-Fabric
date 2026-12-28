package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenCatEntity;

public class QueenCatModel extends GeoModel<QueenCatEntity> {
    // Files: assets/queencats/geckolib/models/humanoid_cat.geo.json and humanoid_cat_armor.geo.json
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cat");
    private static final Identifier ARMOR_MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cat_armor");

    // File: assets/queencats/geckolib/animations/humanoid_cat.animation.json
    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_cat");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(QueenCatRenderer.ARMORED, false) ? ARMOR_MODEL : MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in QueenCatRenderer.addRenderData
        return renderState.getGeckolibData(QueenCatRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(QueenCatEntity animatable) {
        return ANIMATION;
    }
}