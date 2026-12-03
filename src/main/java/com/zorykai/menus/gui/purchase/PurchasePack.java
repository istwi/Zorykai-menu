package com.zorykai.menus.gui.purchase;
import com.zorykai.menus.ZorykaiMenus;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.*;
import static com.zorykai.menus.config.Json.*;
/** Only this exact server pack can enable our private title glyph. Local packs default to vanilla. */
public final class PurchasePack {
 public static final UUID ID=UUID.fromString("b052456f-b276-40e5-9dfc-622d67f4697f");
 public static final Identifier FONT=Identifier.of("zorykaimenus_purchase","ui");
 private static final Map<UUID,UUID> loaded=new HashMap<>();
 public static UUID configuredId(){var a=ZorykaiMenus.instance;if(a==null||a.catalog.get()==null)return ID;try{return UUID.fromString(str(obj(a.catalog.get().config(),"purchaseConfirmation"),"resourcePackId",ID.toString()));}catch(IllegalArgumentException e){return ID;}}
 public static void status(UUID player,ResourcePackStatusC2SPacket packet){
  if(!packet.id().equals(configuredId()))return;
  if(packet.status()==ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED)loaded.put(player,packet.id());else loaded.remove(player);
 }
 public static boolean active(ServerPlayerEntity p){var a=ZorykaiMenus.instance;return a!=null&&bool(obj(a.catalog.get().config(),"purchaseConfirmation"),"resourcePackEnabled",true)&&configuredId().equals(loaded.get(p.getUuid()));}
 public static Text title(ServerPlayerEntity p){return active(p)?Text.literal("\ue100\ue000").styled(s->s.withFont(FONT).withColor(0xffffff).withItalic(false)):Text.literal("Confirmar compra").styled(s->s.withColor(0x5555ff));}
 public static void forget(UUID id){loaded.remove(id);}
 public static void clear(){loaded.clear();}
}
