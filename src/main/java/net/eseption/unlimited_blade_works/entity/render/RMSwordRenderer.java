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
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RMSwordRenderer extends EntityRenderer<RMSwordEntity> {

    private final ItemRenderer itemRenderer;

    public RMSwordRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(RMSwordEntity swordEntity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {

        //Stops it from rendering an empty item
        ItemStack stack = swordEntity.getItemStack();
        if (stack.isEmpty()) {
            return;
        }

        //Orientation
        poseStack.pushPose();
        //X,Y,Z
        poseStack.translate(0, 0.5, 0);

        //Scale
        poseStack.scale(2f, 2f, 2f);

        //Check for default  value, spawn in UBW for default
        if (swordEntity.isGrounded()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(135));
            poseStack.mulPose(Axis.YP.rotationDegrees(-90));
            poseStack.mulPose(Axis.ZP.rotationDegrees(0));
        } else {

            //gets yaw and pitch of look direction via offsets
            float yawY = swordEntity.getLookY();
            float pitch = (-swordEntity.getLookX()) - 45;

            if (yawY < 0) {
                yawY += 360;
            }

            //(Direction East,North,W,S , Look Value)
            //Direct
            // 0    - -90
            // 90   - 180
            // 180  - 90
            // 270  - -0

            //inbetween values (Direction, Look Values)
            // 0 - 90 -> (-90, -180)
            // 90 - 180 -> (180, 90)
            // 180 - 270 -> (90, 0)
            // 270 - 0 -> (0, -90)

            poseStack.mulPose(Axis.XP.rotationDegrees(0));
            poseStack.mulPose(Axis.YP.rotationDegrees(yawY));// + randomYawOffset));
            poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));// + RandomPitchOffset));

        }

        if (swordEntity.getDeltaMovement() == Vec3.ZERO) {
            poseStack.mulPose(Axis.XP.rotationDegrees(135));
            poseStack.mulPose(Axis.YP.rotationDegrees(-90));
            poseStack.mulPose(Axis.ZP.rotationDegrees(0));
        }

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

    //Item atlas for all textures
    @Override
    public ResourceLocation getTextureLocation(RMSwordEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

}
