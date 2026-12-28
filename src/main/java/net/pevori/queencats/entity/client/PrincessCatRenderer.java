package net.pevori.queencats.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.google.common.collect.Maps;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessCatEntity;
import net.pevori.queencats.entity.variant.HumanoidCatVariant;
import org.jetbrains.annotations.Nullable;

import java.util.Map;


public class PrincessCatRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<PrincessCatEntity, R> {

    public static final Map<HumanoidCatVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidCatVariant.class), map -> {
                map.put(HumanoidCatVariant.WHITE, texture("white"));
                map.put(HumanoidCatVariant.BLACK, texture("black"));
                map.put(HumanoidCatVariant.CALICO, texture("calico"));
                map.put(HumanoidCatVariant.CALLAS, texture("callas"));
            });

    public static final Identifier MOGU_TEXTURE = texture("mogu");

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_princess_cat_texture", Identifier.class);

    public PrincessCatRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PrincessCatModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_cat/humanoid_cat_" + name + ".png");
    }

    // The only point where the entity is available: copy what rendering needs.
    @Override
    public void addRenderData(PrincessCatEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = animatable.isMogu()
                ? MOGU_TEXTURE
                : LOCATION_BY_VARIANT.getOrDefault(animatable.getVariant(), LOCATION_BY_VARIANT.get(HumanoidCatVariant.WHITE));

        renderState.addGeckolibData(TEXTURE, chosen);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        R state = renderPassInfo.renderState();
        snapshots.ifPresent("head", head -> head
                .setRotX(-state.xRot * Mth.DEG_TO_RAD)
                .setRotY(-state.yRot * Mth.DEG_TO_RAD));
    }
}