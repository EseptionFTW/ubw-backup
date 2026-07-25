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
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.checkerframework.checker.units.qual.A;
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
        //X,Y,Z, center item
        poseStack.translate(0, 0.5, 0);
        //Scale
        poseStack.scale(2f, 2f, 2f);

        //Check for default zero value, spawn in UBW for default
        if (swordEntity.isGrounded()) {
            //Facing down (added look for random rotation values)
            poseStack.mulPose(Axis.XP.rotationDegrees(135 + swordEntity.getLookX()));
            poseStack.mulPose(Axis.YP.rotationDegrees(-90 + swordEntity.getLookY()));
        } else {

            float x = swordEntity.getLookX();
            float y = swordEntity.getLookY();

            poseStack.mulPose(Axis.YP.rotationDegrees(-x - 45));
            poseStack.mulPose(Axis.XP.rotationDegrees(y + 90));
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
    }

    //Item atlas for all textures
    @Override
    public ResourceLocation getTextureLocation(RMSwordEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

}
