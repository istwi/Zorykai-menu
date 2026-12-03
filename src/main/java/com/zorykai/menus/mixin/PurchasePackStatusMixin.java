package com.zorykai.menus.mixin;
import com.mojang.authlib.GameProfile;
import com.zorykai.menus.gui.purchase.PurchasePack;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerCommonNetworkHandler.class)
abstract class PurchasePackStatusMixin {
 @Shadow protected abstract GameProfile getProfile();
 @Inject(method="onResourcePackStatus",at=@At("TAIL"))
 private void zorykai$pack(ResourcePackStatusC2SPacket packet,CallbackInfo ci){PurchasePack.status(getProfile().getId(),packet);}
}
