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
import net.pevori.queencats.entity.custom.QueenBunnyEntity;
import net.pevori.queencats.entity.variant.HumanoidBunnyVariant;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class QueenBunnyRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<QueenBunnyEntity, R> {

    public static final Map<HumanoidBunnyVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidBunnyVariant.class), map -> {
                map.put(HumanoidBunnyVariant.COCOA, texture("cocoa"));
                map.put(HumanoidBunnyVariant.SNOW, texture("snow"));
                map.put(HumanoidBunnyVariant.SUNDAY, texture("sunday"));
                map.put(HumanoidBunnyVariant.STRAWBERRY, texture("strawberry"));
            });

    public static final Identifier ALMOND_TEXTURE = texture("almond");

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_queen_bunny_texture", Identifier.class);

    static final DataTicket<Boolean> ARMORED =
            DataTicket.create("queencats_queen_bunny_armored", Boolean.class);

    public QueenBunnyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QueenBunnyModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_bunny/humanoid_bunny_" + name + ".png");
    }

    // The only point where the entity is available: copy what rendering needs.
    @Override
    public void addRenderData(QueenBunnyEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = animatable.isPekora()
                ? ALMOND_TEXTURE
                : LOCATION_BY_VARIANT.getOrDefault(animatable.getBunnyVariant(), LOCATION_BY_VARIANT.get(HumanoidBunnyVariant.SNOW));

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