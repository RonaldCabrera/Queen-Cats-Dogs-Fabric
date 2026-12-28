package net.pevori.queencats.entity.client;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessBunnyEntity;

public class PrincessBunnyModel extends GeoModel<PrincessBunnyEntity> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_bunny_children");
    private static final Identifier ANIMATION =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_bunny");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        // Chosen in PrincessBunnyRenderer.addRenderData
        return renderState.getGeckolibData(PrincessBunnyRenderer.TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(PrincessBunnyEntity animatable) {
        return ANIMATION;
    }
}