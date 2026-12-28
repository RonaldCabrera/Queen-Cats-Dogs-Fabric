package net.pevori.queencats.entity.client;

import java.util.Map;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.google.common.collect.Maps;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessCowEntity;
import net.pevori.queencats.entity.variant.HumanoidCowVariant;
import org.jetbrains.annotations.Nullable;

public class PrincessCowRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<PrincessCowEntity, R> {

    public static final Map<HumanoidCowVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidCowVariant.class), map -> {
                map.put(HumanoidCowVariant.COFFEE, texture("coffee"));
                map.put(HumanoidCowVariant.MILKSHAKE, texture("milkshake"));
                map.put(HumanoidCowVariant.MOOSHROOM, texture("mooshroom"));
                map.put(HumanoidCowVariant.MOOBLOOM, texture("moobloom"));
                map.put(HumanoidCowVariant.WOOLY, texture("wooly"));
            });

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_princess_cow_texture", Identifier.class);

    public PrincessCowRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PrincessCowModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_cow/humanoid_cow_" + name + ".png");
    }

    // The only point where the entity is available: copy what rendering needs.
    @Override
    public void addRenderData(PrincessCowEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = LOCATION_BY_VARIANT.getOrDefault(animatable.getCowVariant(),
                LOCATION_BY_VARIANT.get(HumanoidCowVariant.MILKSHAKE));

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