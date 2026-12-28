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
import net.minecraft.world.entity.EquipmentSlot;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.QueenCowEntity;
import net.pevori.queencats.entity.variant.HumanoidCowVariant;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class QueenCowRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<QueenCowEntity, R> {

    public static final Map<HumanoidCowVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidCowVariant.class), map -> {
                map.put(HumanoidCowVariant.COFFEE, texture("coffee"));
                map.put(HumanoidCowVariant.MILKSHAKE, texture("milkshake"));
                map.put(HumanoidCowVariant.MOOSHROOM, texture("mooshroom"));
                map.put(HumanoidCowVariant.MOOBLOOM, texture("moobloom"));
                map.put(HumanoidCowVariant.WOOLY, texture("wooly"));
            });

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_queen_cow_texture", Identifier.class);

    static final DataTicket<Boolean> ARMORED =
            DataTicket.create("queencats_queen_cow_armored", Boolean.class);

    public QueenCowRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QueenCowModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_cow/humanoid_cow_" + name + ".png");
    }

    @Override
    public void addRenderData(QueenCowEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = LOCATION_BY_VARIANT.getOrDefault(animatable.getCowVariant(),
                LOCATION_BY_VARIANT.get(HumanoidCowVariant.MILKSHAKE));

        renderState.addGeckolibData(TEXTURE, chosen);
        renderState.addGeckolibData(ARMORED, animatable.hasItemInSlot(EquipmentSlot.CHEST));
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