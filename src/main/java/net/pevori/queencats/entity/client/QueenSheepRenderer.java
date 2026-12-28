package net.pevori.queencats.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.pevori.queencats.entity.custom.QueenSheepEntity;
import org.jetbrains.annotations.Nullable;

public class QueenSheepRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<QueenSheepEntity, R> {

    private static final DataTicket<Boolean> SHEARED =
            DataTicket.create("queencats_queen_sheep_sheared", Boolean.class);

    static final DataTicket<Boolean> ARMORED =
            DataTicket.create("queencats_queen_sheep_armored", Boolean.class);

    public QueenSheepRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QueenSheepModel());
        withRenderLayer(new QueenSheepWoolLayer<>(this));
    }

    @Override
    public void addRenderData(QueenSheepEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(SHEARED, animatable.isSheared());
        renderState.addGeckolibData(ARMORED, animatable.hasItemInSlot(EquipmentSlot.CHEST));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        R state = renderPassInfo.renderState();
        boolean sheared = state.getGeckolibData(SHEARED);

        snapshots.ifPresent("overgrown", overgrown -> overgrown
                .skipRender(sheared)
                .skipChildrenRender(sheared));

        snapshots.ifPresent("head", head -> head
                .setRotX(-state.xRot * Mth.DEG_TO_RAD)
                .setRotY(-state.yRot * Mth.DEG_TO_RAD));
    }
}