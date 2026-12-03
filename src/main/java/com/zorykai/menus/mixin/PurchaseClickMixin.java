package com.zorykai.menus.mixin;
import com.zorykai.menus.gui.purchase.PurchaseConfirmation;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** All unrelated handlers retain vanilla's packet behavior. */
@Mixin(ServerPlayNetworkHandler.class)
abstract class PurchaseClickMixin {
 @Shadow public ServerPlayerEntity player;
 @Inject(method="onClickSlot",at=@At("HEAD"),cancellable=true)
 private void zorykai$purchase(ClickSlotC2SPacket packet,CallbackInfo ci){
  // Vanilla schedules network-thread invocations back to the main server thread.
  if(!player.getServer().isOnThread())return;
  if(!PurchaseConfirmation.acceptClick(player,packet.getSyncId(),packet.getRevision()))ci.cancel();
 }
}
