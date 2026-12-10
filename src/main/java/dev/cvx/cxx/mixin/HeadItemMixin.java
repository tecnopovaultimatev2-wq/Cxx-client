package dev.cvx.cxx.mixin;

import dev.cvx.cxx.Cxx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** China hat: puts the hat model into the local player's head-item slot (render only). */
@Mixin(LivingEntityRenderer.class)
public abstract class HeadItemMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void cxx$chinaHat(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (Cxx.chinaHat && entity == mc.player) {
            mc.getItemModelResolver().updateForLiving(state.headItem, Cxx.hatStack(), ItemDisplayContext.HEAD, entity);
        }
    }
}
