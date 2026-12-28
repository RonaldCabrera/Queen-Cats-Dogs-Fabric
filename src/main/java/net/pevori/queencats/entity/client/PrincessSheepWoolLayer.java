package net.pevori.queencats.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.HumanoidSheepEntity;
import net.pevori.queencats.entity.custom.PrincessSheepEntity;
import org.jetbrains.annotations.Nullable;

public class PrincessSheepWoolLayer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoRenderLayer<PrincessSheepEntity, Void, R> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "textures/entity/queen_sheep/humanoid_sheep_wool.png");
    private static final DataTicket<Integer> WOOL_COLOR =
            DataTicket.create("queencats_princess_sheep_wool_color", Integer.class);
    private static final int COLOR_TRANSITION_TICKS = 25;

    public PrincessSheepWoolLayer(GeoRenderer<PrincessSheepEntity, Void, R> renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(PrincessSheepEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(WOOL_COLOR, woolColor(animatable, partialTick));
    }

    private static int woolColor(PrincessSheepEntity sheep, float partialTick) {
        if (!sheep.hasCustomName() || !"jeb_".equals(sheep.getName().getString())) {
            float[] rgb = HumanoidSheepEntity.getRgbColor(sheep.getColor());
            return ARGB.colorFromFloat(1.0F, rgb[0], rgb[1], rgb[2]);
        }

        int totalColors = DyeColor.values().length;
        int cycle = sheep.tickCount / COLOR_TRANSITION_TICKS + sheep.getId();
        float progress = (sheep.tickCount % COLOR_TRANSITION_TICKS + partialTick) / COLOR_TRANSITION_TICKS;

        float[] current = HumanoidSheepEntity.getRgbColor(DyeColor.byId(cycle % totalColors));
        float[] next = HumanoidSheepEntity.getRgbColor(DyeColor.byId((cycle + 1) % totalColors));

        return ARGB.colorFromFloat(1.0F,
                Mth.lerp(progress, current[0], next[0]),
                Mth.lerp(progress, current[1], next[1]),
                Mth.lerp(progress, current[2], next[2]));
    }

    // Draws the model a second time with the wool texture, tinted.
    @Override
    public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
        if (!renderPassInfo.willRender()) {
            return;
        }

        RenderType renderType = this.renderer.getRenderType(renderPassInfo.renderState(), TEXTURE);
        if (renderType == null) {
            return;
        }

        int color = renderPassInfo.renderState().getGeckolibData(WOOL_COLOR);

        renderTasks.order(1).submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, vertexConsumer) -> {
            PoseStack poseStack = renderPassInfo.poseStack();

            poseStack.pushPose();
            poseStack.last().set(pose);
            renderPassInfo.renderPosed(() -> renderPassInfo.model().render(renderPassInfo, vertexConsumer,
                    renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), color));
            poseStack.popPose();
        });
    }
}