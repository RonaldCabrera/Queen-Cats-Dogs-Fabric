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
import net.pevori.queencats.entity.custom.QueenDogEntity;
import net.pevori.queencats.entity.variant.HumanoidDogVariant;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class QueenDogRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<QueenDogEntity, R> {

    public static final Map<HumanoidDogVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(HumanoidDogVariant.class), map -> {
                map.put(HumanoidDogVariant.SHIRO, texture("husky"));
                map.put(HumanoidDogVariant.HUSKY, texture("shiro"));
                map.put(HumanoidDogVariant.CREAM, texture("cream"));
                map.put(HumanoidDogVariant.GRAY, texture("gray"));
            });

    public static final Identifier DOOG_TEXTURE = texture("doog");

    static final DataTicket<Identifier> TEXTURE =
            DataTicket.create("queencats_queen_dog_texture", Identifier.class);

    static final DataTicket<Boolean> ARMORED =
            DataTicket.create("queencats_queen_dog_armored", Boolean.class);

    public QueenDogRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QueenDogModel());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(QueenCats.MOD_ID,
                "textures/entity/queen_dog/humanoid_dog_" + name + ".png");
    }

    // The only point where the entity is available: copy what rendering needs.
    @Override
    public void addRenderData(QueenDogEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Identifier chosen = animatable.isDoog()
                ? DOOG_TEXTURE
                : LOCATION_BY_VARIANT.getOrDefault(animatable.getVariant(), LOCATION_BY_VARIANT.get(HumanoidDogVariant.SHIRO));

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