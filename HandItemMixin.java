package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class HandItemMixin {

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void fakeitem$blockUseItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (player != null && FakeItemClient.isFakeItem(player.getItemInHand(hand))) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, require = 0)
    private void fakeitem$blockUseItemOn(Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (player != null && FakeItemClient.isFakeItem(player.getItemInHand(hand))) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true, require = 0)
    private void fakeitem$blockAttack(Player player, Entity target, CallbackInfo ci) {
        if (player != null && FakeItemClient.isFakeItem(player.getMainHandItem())) {
            ci.cancel();
        }
    }

    @Inject(method = "stopDestroyBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void fakeitem$blockStopDestroy(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null && FakeItemClient.isFakeItem(client.player.getMainHandItem())) {
            ci.cancel();
        }
    }
}
