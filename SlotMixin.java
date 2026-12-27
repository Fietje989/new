package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class SlotMixin {

    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true, require = 0)
    private void fakeitem$blockInventoryClick(int containerId, int slotId, int mouseButton, ClickType clickType, Player player, CallbackInfo ci) {
        if (player == null) {
            return;
        }
        if (clickType == ClickType.THROW) {
            if (slotId >= 0 && slotId < player.getInventory().getContainerSize()) {
                ItemStack stack = player.getInventory().getItem(slotId);
                if (FakeItemClient.isFakeItem(stack)) {
                    ci.cancel();
                }
            }
        }
    }
}
