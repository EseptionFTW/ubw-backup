package net.eseption.unlimited_blade_works.entity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public class RMSwordRenderer extends EntityRenderer<RMSwordEntity> {

    private final ItemRenderer itemRenderer;

    protected RMSwordRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(RMSwordEntity swordEntity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {

        //Orientation
        poseStack.pushPose();
        //X,Y,Z
        poseStack.translate(0, 0.25, 0);

        //Look Down
        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        poseStack.mulPose(Axis.YP.rotationDegrees(swordEntity.tickCount * 2f));

        //render item
        itemRenderer.renderStatic(
                swordEntity.getItemStack(),
                ItemDisplayContext.GROUND,
                light,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                swordEntity.level(),
                swordEntity.getId()
        );

        poseStack.popPose();
        //super.render(swordEntity, yaw, partialTicks, poseStack, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(RMSwordEntity p_114482_) {
        return null;
    }

}
