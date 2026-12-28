package net.pevori.queencats.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.pevori.queencats.entity.custom.PrincessSheepEntity;
import org.jetbrains.annotations.Nullable;

public class PrincessSheepRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<PrincessSheepEntity, R> {

    private static final DataTicket<Boolean> SHEARED =
            DataTicket.create("queencats_princess_sheep_sheared", Boolean.class);

    public PrincessSheepRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PrincessSheepModel());
        withRenderLayer(new PrincessSheepWoolLayer<>(this));
    }

    @Override
    public void addRenderData(PrincessSheepEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(SHEARED, animatable.isSheared());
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