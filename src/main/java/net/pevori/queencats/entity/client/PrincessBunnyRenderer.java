package net.pevori.queencats.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.PrincessBunnyEntity;
import net.pevori.queencats.entity.variant.HumanoidBunnyVariant;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class PrincessBunnyRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<PrincessBunnyEntity, R> {

    public static final Map<HumanoidBunnyVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidBunnyVariant.class), map -> {
                map.put(HumanoidBunnyVariant.COCOA, texture("cocoa"));
                map.put(HumanoidBunnyVariant.SNOW, texture("snow"));
                map.put(HumanoidBunnyVariant.SUNDAY, texture("sunday"));
                map.put(HumanoidBunnyVariant.STRAWBERRY, texture("strawberry"));
            });

    public static final Identifier ALMOND_TEXTURE = texture("almond");

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_princess_bunny_texture", Identifier.class);

    public PrincessBunnyRenderer(EntityRendererProvider.Context context) {
        super(context, new PrincessBunnyModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_bunny/humanoid_bunny_" + name + ".png");
    }

    @Override
    public void addRenderData(PrincessBunnyEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = animatable.isPekora()
                ? ALMOND_TEXTURE
                : LOCATION_BY_VARIANT.getOrDefault(animatable.getBunnyVariant(), LOCATION_BY_VARIANT.get(HumanoidBunnyVariant.SNOW));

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