package com.zorykai.menus.checks;
import com.zorykai.menus.*;
import com.zorykai.menus.gui.*;
import com.zorykai.menus.gui.purchase.*;
import com.zorykai.menus.shops.*;
import com.zorykai.menus.util.ItemsJson;
import com.google.gson.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.text.Text;
import net.impactdev.impactor.api.economy.EconomyService;
import net.kyori.adventure.key.Key;
import java.nio.file.*;
import java.math.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import static com.zorykai.menus.config.Json.*;
public final class PurchaseChecks implements ModInitializer {
 ZorykaiMenus app;ServerPlayerEntity p;boolean started;volatile boolean done;int checks;final List<String> assertions=new ArrayList<>();
 <T>T main(Supplier<T> task){var f=new CompletableFuture<T>();app.server.execute(()->{try{f.complete(task.get());}catch(Throwable e){f.completeExceptionally(e);}});return f.join();}
 void act(Runnable r){main(()->{r.run();return true;});}
 void check(boolean yes,String text){if(!yes)throw new AssertionError(text);checks++;assertions.add(text);}
 public void onInitialize(){ServerTickEvents.END_SERVER_TICK.register(server->{
  if(!Boolean.getBoolean("zorykai.purchaseChecks"))return;
  if(done){if(Files.exists(ZorykaiMenus.ROOT.resolve("integration-results.json")))server.stop(false);return;}
  if(!started&&!server.getPlayerManager().getPlayerList().isEmpty()&&ZorykaiMenus.instance.menus!=null){started=true;app=ZorykaiMenus.instance;p=server.getPlayerManager().getPlayerList().getFirst();new Thread(this::run,"purchase-confirmation-checks").start();}
 });}
 LockedMenu menu(){return (LockedMenu)p.currentScreenHandler;}
 JsonObject product(){return arr(app.catalog.get().shops().get("example"),"products").get(0).getAsJsonObject();}
 void open(int q){act(()->app.menus.confirm(p,new Menus.Location(true,"example",1),product(),false,q,app.catalog.get().revision()));pause();}
 void pause(){try{Thread.sleep(100);}catch(InterruptedException e){throw new RuntimeException(e);}}
 void click(int slot){act(()->{if(p.currentScreenHandler instanceof LockedMenu m)m.onSlotClick(slot,0,SlotActionType.PICKUP,p);});pause();}
 int quantity(){return main(()->Integer.parseInt(menu().getInventory().getStack(PurchaseConfirmation.QUANTITY).getName().getString().replaceAll("[^0-9]","")));}
 BigDecimal balance(){return app.economy.balance(p.getUuid()).join();}
 void funds(String amount){var eco=EconomyService.instance();var account=eco.account(eco.currencies().currency(Key.key("impactor:dollars")).orElseThrow(),p.getUuid()).join();if(!account.set(new BigDecimal(amount)).successful())throw new AssertionError("funds");eco.save(account).join();}
 void clear(){act(()->{p.closeHandledScreen();p.getInventory().clear();});}
 void reload(){check(main(()->app.catalog.reload(app.server,true).isEmpty()),"Catalog reload accepted");}
 void waitDone(){for(int i=0;i<150;i++){if(main(()->{try{return app.trades.pending()==0;}catch(Exception e){throw new RuntimeException(e);}})){pause();return;}pause();}throw new AssertionError("Transaction stuck");}
 void pack(UUID id,ResourcePackStatusC2SPacket.Status status){act(()->p.networkHandler.onResourcePackStatus(new ResourcePackStatusC2SPacket(id,status)));pause();}
 List<ItemStack> contents(){var result=new ArrayList<ItemStack>();var inv=menu().getInventory();for(int i=0;i<inv.size();i++)result.add(inv.getStack(i).copy());return result;}
 List<ItemStack> snapshot(){return main(this::contents);}
 void run(){boolean passed=false;String error="";String originalShop="";try{
  originalShop=Files.readString(ZorykaiMenus.ROOT.resolve("shops/example.json"));
  clear();funds("10000");check(!main(()->PurchasePack.active(p)),"No resource pack uses vanilla fallback");
  open(1);var initial=main(()->p.currentScreenHandler);int sync=main(()->menu().syncId);
  check(main(()->PurchasePack.title(p).getString().equals("Confirmar compra")),"Fallback title has no missing private glyph");
  check(main(()->menu().getInventory().getStack(PurchaseConfirmation.PRODUCT).isOf(Items.STONE)),"Product icon is the actual item, not its configured icon surrogate");
  int[] values={1,16,32,64};for(int i=0;i<4;i++){final int index=i;click(PurchaseConfirmation.QUICK[i]);check(quantity()==values[i],"Quick quantity x"+values[i]);check(main(()->p.currentScreenHandler==initial&&menu().syncId==sync),"Quick selection retains screen and sync ID "+values[i]);check(main(()->menu().getInventory().getStack(PurchaseConfirmation.QUICK[index]).hasGlint()),"Selected quick option glows "+values[i]);}
  click(36);check(quantity()==54,"Minus ten");click(38);check(quantity()==53,"Minus one");click(41);check(quantity()==54,"Plus one");click(43);check(quantity()==64,"Plus ten");
  click(27);click(36);check(quantity()==1,"Minimum clamps to one");open(2304);click(43);check(quantity()==2304,"Configured maximum clamp");check(balance().compareTo(new BigDecimal("10000"))==0,"All selection changes leave balance untouched");
  open(1);int oldRevision=main(()->menu().getRevision());int purchaseSync=main(()->menu().syncId);click(31);
  act(()->p.networkHandler.onClickSlot(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(purchaseSync,oldRevision,48,0,SlotActionType.PICKUP,ItemStack.EMPTY,new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())));pause();check(balance().compareTo(new BigDecimal("10000"))==0&&main(()->p.currentScreenHandler instanceof LockedMenu),"Stale native click packet cannot confirm a newly updated quantity");
  int freshRevision=main(()->menu().getRevision());act(()->p.networkHandler.onClickSlot(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(purchaseSync,freshRevision,48,0,SlotActionType.PICKUP,ItemStack.EMPTY,new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())));waitDone();check(balance().compareTo(new BigDecimal("9920"))==0&&main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==32,"Fresh native click packet confirms the shown quote exactly once");clear();funds("10000");
  funds("6");open(1);var same=main(()->p.currentScreenHandler);click(34);check(quantity()==2,"Buy maximum respects low balance");check(main(()->p.currentScreenHandler==same),"Maximum updates the same screen");
  funds("10000");clear();act(()->{for(int i=0;i<36;i++)p.getInventory().main.set(i,new ItemStack(Items.DIRT,64));p.getInventory().main.set(0,new ItemStack(Items.STONE,60));});open(1);click(34);check(quantity()==4,"Buy maximum uses partial matching stack capacity");
  act(()->p.getInventory().main.get(0).set(DataComponentTypes.CUSTOM_NAME,Text.literal("Other components")));click(34);check(quantity()==4,"Zero-capacity maximum does not replace selection or spend money");check(balance().compareTo(new BigDecimal("10000"))==0,"Maximum with no space does not debit");
  clear();var shop=parse(originalShop);var prod=arr(shop,"products").get(0).getAsJsonObject();prod.addProperty("maxQuantity",3);Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),GSON.toJson(shop));reload();open(1);click(32);check(quantity()==3,"Quick x64 respects product limit");click(34);check(quantity()==3,"Maximum respects product limit");
  Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),originalShop);reload();clear();funds("36");
  act(()->app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"lp user "+p.getGameProfile().getName()+" permission set zorykaimenus.discount.vipplus true"));Thread.sleep(500);open(1);click(34);check(quantity()==16,"VIP discount participates in maximum calculation");check(main(()->menu().getInventory().getStack(15).getName().getString().contains("36")),"Financial total uses actual rounded VIP quote");
  act(()->app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"lp user "+p.getGameProfile().getName()+" permission unset zorykaimenus.discount.vipplus"));Thread.sleep(500);click(48);waitDone();check(balance().compareTo(new BigDecimal("36"))==0,"Changed VIP price cannot charge old frozen quote");
  clear();funds("10000");open(16);reload();click(48);check(balance().compareTo(new BigDecimal("10000"))==0&&main(()->p.currentScreenHandler==p.playerScreenHandler),"Configuration revision change closes stale confirmation without debit");
  clear();funds("10000");open(1);var before=main(()->InventoryPlan.copy(p.getInventory().main));act(()->{for(var action:SlotActionType.values())if(action!=SlotActionType.PICKUP)menu().onSlotClick(10,0,action,p);});check(main(()->InventoryPlan.same(before,p.getInventory().main)&&menu().getCursorStack().isEmpty()),"Purchase inventory mutation remains locked");
  var screen=main(()->menu());act(()->{screen.onSlotClick(48,0,SlotActionType.PICKUP,p);screen.onSlotClick(49,0,SlotActionType.PICKUP,p);});waitDone();check(balance().compareTo(new BigDecimal("9997.50"))==0&&main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==1,"Double click debits and delivers exactly once through durable journal");
  clear();funds("1");open(1);click(48);waitDone();check(balance().compareTo(BigDecimal.ONE)==0&&main(()->p.getInventory().main.stream().allMatch(ItemStack::isEmpty)),"Insufficient funds preserves balance and inventory");
  // Nonstackable and component-sensitive items use the existing native capacity function.
  act(()->{p.getInventory().clear();for(int i=0;i<36;i++)p.getInventory().main.set(i,new ItemStack(Items.DIRT,64));p.getInventory().main.set(0,ItemStack.EMPTY);});
  check(main(()->InventoryPlan.capacity(p.getInventory().main,new ItemStack(Items.DIAMOND_SWORD),2304))==1,"Maximum capacity respects non-stackable item size");
  clear();funds("10000");act(()->app.menus.open(p,false,"main",1,false));pause();var ordinary=snapshot();act(()->app.menus.open(p,true,"example",1,false));pause();var shopBefore=snapshot();act(()->app.menus.confirm(p,new Menus.Location(true,"example",1),product(),true,1,app.catalog.get().revision()));pause();var sale=snapshot();
  pack(UUID.randomUUID(),ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED);check(!main(()->PurchasePack.active(p)),"Another mod pack UUID cannot enable checkout glyph");
  pack(PurchasePack.ID,ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED);check(main(()->PurchasePack.active(p)),"Only exact loaded pack UUID enables private title");
  act(()->app.menus.open(p,false,"main",1,false));pause();check(main(()->InventoryPlan.same(ordinary,contents())),"Other menus unchanged after pack load");
  act(()->app.menus.open(p,true,"example",1,false));pause();check(main(()->InventoryPlan.same(shopBefore,contents())),"Normal shop unchanged after pack load");
  act(()->app.menus.confirm(p,new Menus.Location(true,"example",1),product(),true,1,app.catalog.get().revision()));pause();check(main(()->InventoryPlan.same(sale,contents())),"Sale confirmation byte-equivalent item layout after pack load");
  open(1);check(main(()->PurchasePack.title(p).getString().contains("\ue000")),"Purchase alone gets namespaced private bitmap glyph");check(main(()->menu().getInventory().getStack(27).get(DataComponentTypes.CUSTOM_MODEL_DATA)==null),"Loaded pack keeps original vanilla item models");
  var packed=main(()->p.currentScreenHandler);click(29);check(quantity()==16&&main(()->p.currentScreenHandler==packed),"Resource-pack quantity updates in place");
  click(51);check(balance().compareTo(new BigDecimal("10000"))==0,"Packed cancel never debits");
  pack(PurchasePack.ID,ResourcePackStatusC2SPacket.Status.DECLINED);open(1);check(!main(()->PurchasePack.active(p))&&main(()->menu().getInventory().getStack(27).get(DataComponentTypes.CUSTOM_MODEL_DATA)==null),"Declined pack uses vanilla title and original icons");
  act(()->app.menus.open(p,false,"main",1,false));act(()->app.menus.open(p,true,"example",1,true));open(1);click(29);click(45);check(main(()->menu().getInventory().size()==27&&menu().getInventory().getStack(11).isOf(Items.STONE)),"Back returns to parent shop page after quantity changes");click(18);check(main(()->menu().getInventory().getStack(11).isOf(Items.EMERALD)),"Previous navigation history survives purchase updates");
  passed=true;
 }catch(Throwable e){error=e.toString();ZorykaiMenus.LOG.error("Purchase checks failed",e);}finally{
  try{if(!originalShop.isEmpty())Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),originalShop);Files.writeString(Path.of("purchase-results.json"),GSON.toJson(Map.of("passed",passed,"checks",checks,"message",error,"assertions",assertions)));}catch(Exception e){e.printStackTrace();}
  if(passed){act(()->{app.catalog.reload(app.server,true);app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"zcheck");});done=true;}else app.server.execute(()->app.server.stop(false));
 }}
}
