package dev.snapshift.mixin;

import dev.snapshift.Motion;
import dev.snapshift.Settings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class HeldItemMixin {
    @Inject(method={"applyEquipOffset", "method_3224"}, at=@At("HEAD"), cancellable=true, remap=false)
    private void snapshift$equip(MatrixStack matrices, Arm arm, float equip, CallbackInfo ci) {
        if (Settings.draw == Settings.Draw.VANILLA) return;
        var player = MinecraftClient.getInstance().player;
        if (player == null || player.isUsingItem()) return;
        Hand hand = arm == player.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        ItemStack held = player.getStackInHand(hand);
        if (Motion.draw(matrices, arm == Arm.RIGHT ? 1 : -1, equip, held)) ci.cancel();
    }
    @Inject(method={"swingArm", "method_65816"}, at=@At("HEAD"), cancellable=true, remap=false)
    private void snapshift$swing(float progress, MatrixStack matrices, int side, Arm arm, CallbackInfo ci) {
        if (Settings.swing == Settings.Swing.VANILLA) return;
        var player = MinecraftClient.getInstance().player;
        if (player == null || player.isUsingItem()) return;
        if (Motion.swing(matrices, side, progress, player.getMainHandStack())) ci.cancel();
    }
    // Immediately after vanilla pushes per-hand transforms. The mapped and intermediary
    // INVOKEs are listed as alternatives, so exactly one resolves in either environment.
    @Inject(method={"renderFirstPersonItem", "method_3228"}, at={
        @At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;push()V",shift=At.Shift.AFTER),
        @At(value="INVOKE",target="Lnet/minecraft/class_4587;method_22903()V",shift=At.Shift.AFTER)
    }, remap=false)
    private void snapshift$bare(AbstractClientPlayerEntity player, float tick, float pitch, Hand hand,
                                float swing, ItemStack stack, float equip, MatrixStack matrices,
                                OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        float mainSide = player.getMainArm() == Arm.RIGHT ? 1 : -1;
        float side = hand == Hand.MAIN_HAND ? mainSide : -mainSide;
        Motion.editor(matrices, side);
        if (hand == Hand.MAIN_HAND && stack.isEmpty() && !player.isInvisible())
            Motion.bare(matrices, side, equip, swing);
    }
}
