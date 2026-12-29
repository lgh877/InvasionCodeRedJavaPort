package com.sweegy.invasioncodered.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sweegy.invasioncodered.client.renderer.CustomRenderTypes;
import com.sweegy.invasioncodered.interfaces.ICustomGlint;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> {

    @Inject(
            //? if <1.21.1 {
            method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
            //?} else {
            
            /*method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            
            *///?}
            at = @At("HEAD")
    )
    //? if <1.21.1 {
    private void captureArmorStack(PoseStack pPoseStack, MultiBufferSource pBuffer, T pLivingEntity, EquipmentSlot pSlot, int pPackedLight, A pModel, CallbackInfo ci) {
    //?} else {
    
    /*private void captureArmorStack(PoseStack pPoseStack, MultiBufferSource pBuffer, T pLivingEntity, EquipmentSlot pSlot, int pPackedLight, A pModel, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
    
    *///?}
        ItemStack stack = pLivingEntity.getItemBySlot(pSlot);
        ICustomGlint.CURRENT_ITEM.set(stack);
    }

    @Inject(
            //? if <1.21.1 {
            method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
            //?} else {
            
            /*method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            
            *///?}
            at = @At("RETURN")
    )
    //? if <1.21.1 {
    private void clearArmorStack(PoseStack pPoseStack, MultiBufferSource pBuffer, T pLivingEntity, EquipmentSlot pSlot, int pPackedLight, A pModel, CallbackInfo ci) {
    //?} else {
    
    /*private void clearArmorStack(PoseStack pPoseStack, MultiBufferSource pBuffer, T pLivingEntity, EquipmentSlot pSlot, int pPackedLight, A pModel, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
    
    *///?}
        ICustomGlint.CURRENT_ITEM.remove();
    }

    @Inject(method = "renderGlint(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void invasioncodered$renderCustomGlint(PoseStack poseStack, MultiBufferSource buffers, int light,
                                                  Model model, CallbackInfo ci) {
        ItemStack stack = ICustomGlint.CURRENT_ITEM.get();
        if (stack != null && stack.getItem() instanceof ICustomGlint glint && glint.hasCustomGlint(stack)) {
            ResourceLocation texture = glint.getCustomGlintTexture(stack);
            if (texture != null) {
                model.renderToBuffer(poseStack, buffers.getBuffer(CustomRenderTypes.getCustomArmorEntityGlint(texture)),
                        //? if <1.21.1 {
                        light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                        //?} else {
                        
                        /*light, OverlayTexture.NO_OVERLAY);
                        
                        *///?}
                ci.cancel();
            }
        }
    }
}
