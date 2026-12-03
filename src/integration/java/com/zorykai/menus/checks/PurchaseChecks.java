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
 int quantity(){return main(()->menu().getInventory().getStack(PurchaseConfirmation.PRODUCT).getCount());}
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
  open(32);var initial=main(()->p.currentScreenHandler);int sync=main(()->menu().syncId);
  check(main(()->PurchasePack.title(p).getString().equals("Confirmar compra")),"Fallback title has no missing private glyph");
  check(main(()->menu().getInventory().getStack(PurchaseConfirmation.PRODUCT).isOf(Items.STONE)),"Large product frame shows actual purchased item");
  check(main(()->contents().stream().filter(v->!v.isEmpty()).count())==9,"Only product, four quantity controls, maximum and three footer actions remain");
  check(main(()->contents().stream().noneMatch(v->v.isOf(Items.PAPER)||v.isOf(Items.EMERALD)||v.isOf(Items.DIAMOND)||v.isOf(Items.GOLD_INGOT))),"Redundant papers and financial indicator items are absent");
  int[] expected={22,21,22,32};for(int i=0;i<4;i++){click(PurchaseConfirmation.DELTAS[i]);check(quantity()==expected[i],"Quantity adjustment "+new int[]{-10,-1,1,10}[i]);check(main(()->p.currentScreenHandler==initial&&menu().syncId==sync),"Adjustment keeps same screen and sync ID "+i);}
  open(1);click(PurchaseConfirmation.DELTAS[0]);check(quantity()==1,"Minimum clamps to one");open(2304);click(PurchaseConfirmation.DELTAS[3]);check(quantity()==64,"Purchase quantity clamps to64 on product icon");
  check(main(()->{var buf=new net.minecraft.network.RegistryByteBuf(io.netty.buffer.Unpooled.buffer(),p.getRegistryManager());try{ItemStack.OPTIONAL_PACKET_CODEC.encode(buf,menu().getInventory().getStack(PurchaseConfirmation.PRODUCT));return ItemStack.OPTIONAL_PACKET_CODEC.decode(buf).getCount()==64;}finally{buf.release();}}),"64-unit display survives native packet codec");
  check(balance().compareTo(new BigDecimal("10000"))==0,"All quantity adjustments leave balance untouched");
  open(1);int oldRevision=main(()->menu().getRevision());int purchaseSync=main(()->menu().syncId);click(PurchaseConfirmation.DELTAS[3]);
  act(()->p.networkHandler.onClickSlot(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(purchaseSync,oldRevision,PurchaseConfirmation.CONFIRM,0,SlotActionType.PICKUP,ItemStack.EMPTY,new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())));pause();check(balance().compareTo(new BigDecimal("10000"))==0&&main(()->p.currentScreenHandler instanceof LockedMenu),"Stale native click cannot confirm an updated quantity");
  int freshRevision=main(()->menu().getRevision());act(()->p.networkHandler.onClickSlot(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(purchaseSync,freshRevision,PurchaseConfirmation.CONFIRM,0,SlotActionType.PICKUP,ItemStack.EMPTY,new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())));waitDone();check(balance().compareTo(new BigDecimal("9972.50"))==0&&main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==11,"Fresh native click confirms exact quote once");clear();funds("10000");
  open(999);click(PurchaseConfirmation.MAXIMUM);check(quantity()==64,"Maximum capped to64 with abundant funds and space");check(main(()->menu().getInventory().getStack(37).isOf(Items.LIME_CONCRETE)&&menu().getInventory().getStack(40).isOf(Items.RED_CONCRETE)&&menu().getInventory().getStack(43).getName().getString().contains("Voltar")),"Footer confirm left cancel center back right");var persistent=main(()->p.currentScreenHandler);for(int n=1;n<=3;n++){click(PurchaseConfirmation.CONFIRM);waitDone();final int expectedItems=n*64;check(main(()->p.currentScreenHandler==persistent)&&quantity()==64,"Repeat purchase keeps screen and 64 selection "+n);check(main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==expectedItems&&balance().compareTo(new BigDecimal("10000").subtract(new BigDecimal("160").multiply(BigDecimal.valueOf(n))))==0,"Repeat purchase exact delivery and debit "+n);}clear();funds("10000");
  act(()->app.trades.submit(p,"example","stone",false,65,app.catalog.get().revision()));check(balance().compareTo(new BigDecimal("10000"))==0&&main(()->p.getInventory().main.stream().allMatch(ItemStack::isEmpty)),"Direct purchase above64 refused without debit");
  act(()->{for(int i=0;i<35;i++)p.getInventory().main.set(i,new ItemStack(Items.DIRT,64));});open(64);var spaceScreen=main(()->p.currentScreenHandler);click(PurchaseConfirmation.CONFIRM);waitDone();click(PurchaseConfirmation.CONFIRM);waitDone();check(balance().compareTo(new BigDecimal("9840"))==0&&main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==64,"Repeated purchase stops without extra debit when inventory fills");check(main(()->p.currentScreenHandler==spaceScreen)&&quantity()==64,"Full inventory keeps same confirmation and quantity");clear();funds("10000");
  funds("6");open(1);var same=main(()->p.currentScreenHandler);click(PurchaseConfirmation.MAXIMUM);check(quantity()==2,"Maximum respects low balance");check(main(()->p.currentScreenHandler==same),"Maximum updates the same screen");check(main(()->menu().getInventory().getStack(PurchaseConfirmation.MAXIMUM).hasGlint()),"Selected maximum has native highlight");
  funds("10000");clear();act(()->{for(int i=0;i<36;i++)p.getInventory().main.set(i,new ItemStack(Items.DIRT,64));p.getInventory().main.set(0,new ItemStack(Items.STONE,60));});open(1);click(PurchaseConfirmation.MAXIMUM);check(quantity()==4,"Maximum uses partial matching stack capacity");
  act(()->p.getInventory().main.get(0).set(DataComponentTypes.CUSTOM_NAME,Text.literal("Other components")));click(PurchaseConfirmation.MAXIMUM);check(quantity()==4&&balance().compareTo(new BigDecimal("10000"))==0,"Incompatible components give no capacity or debit");
  clear();var shop=parse(originalShop);arr(shop,"products").get(0).getAsJsonObject().addProperty("maxQuantity",3);Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),GSON.toJson(shop));reload();open(1);click(PurchaseConfirmation.DELTAS[3]);check(quantity()==3,"Plus ten respects product limit");click(PurchaseConfirmation.MAXIMUM);check(quantity()==3,"Maximum respects product limit");
  Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),originalShop);reload();clear();funds("36");
  act(()->app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"lp user "+p.getGameProfile().getName()+" permission set zorykaimenus.discount.vipplus true"));Thread.sleep(500);open(1);click(PurchaseConfirmation.MAXIMUM);check(quantity()==16,"VIP discount participates in maximum calculation");check(main(()->menu().getInventory().getStack(PurchaseConfirmation.CONFIRM).get(DataComponentTypes.LORE).lines().stream().anyMatch(v->v.getString().contains("36"))),"Confirmation tooltip shows actual rounded VIP total");
  act(()->app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"lp user "+p.getGameProfile().getName()+" permission unset zorykaimenus.discount.vipplus"));Thread.sleep(500);click(PurchaseConfirmation.CONFIRM);waitDone();check(balance().compareTo(new BigDecimal("36"))==0,"Changed VIP price cannot debit frozen quote");
  clear();funds("10000");open(16);reload();click(PurchaseConfirmation.CONFIRM);check(balance().compareTo(new BigDecimal("10000"))==0&&main(()->p.currentScreenHandler==p.playerScreenHandler),"Revision change refuses stale purchase without debit");
  clear();funds("10000");open(2304);var before=main(()->InventoryPlan.copy(p.getInventory().main));act(()->{for(var action:SlotActionType.values())if(action!=SlotActionType.PICKUP)menu().onSlotClick(PurchaseConfirmation.PRODUCT,0,action,p);});check(main(()->InventoryPlan.same(before,p.getInventory().main)&&menu().getCursorStack().isEmpty()),"Product display cannot be extracted into player inventory");
  open(1);var screen=main(()->menu());act(()->{screen.onSlotClick(PurchaseConfirmation.CONFIRM,0,SlotActionType.PICKUP,p);screen.onSlotClick(45,0,SlotActionType.PICKUP,p);});waitDone();check(balance().compareTo(new BigDecimal("9997.50"))==0&&main(()->InventoryPlan.available(p.getInventory().main,new ItemStack(Items.STONE)))==1,"Repeated clicks across same large button debit once");
  clear();funds("1");open(1);click(PurchaseConfirmation.CONFIRM);waitDone();check(balance().compareTo(BigDecimal.ONE)==0&&main(()->p.getInventory().main.stream().allMatch(ItemStack::isEmpty)),"Insufficient funds leaves inventory and balance intact");
  act(()->{p.getInventory().clear();for(int i=0;i<36;i++)p.getInventory().main.set(i,new ItemStack(Items.DIRT,64));p.getInventory().main.set(0,ItemStack.EMPTY);});check(main(()->InventoryPlan.capacity(p.getInventory().main,new ItemStack(Items.DIAMOND_SWORD),2304))==1,"Capacity respects non-stackable products");
  clear();funds("10000");act(()->app.menus.open(p,false,"main",1,false));pause();var ordinary=snapshot();act(()->app.menus.open(p,true,"example",1,false));pause();var shopBefore=snapshot();act(()->app.menus.confirm(p,new Menus.Location(true,"example",1),product(),true,1,app.catalog.get().revision()));pause();var sale=snapshot();
  pack(UUID.randomUUID(),ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED);check(!main(()->PurchasePack.active(p)),"Other pack UUID cannot enable private title");pack(PurchasePack.ID,ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED);check(main(()->PurchasePack.active(p)),"Matching loaded UUID activates private title");
  act(()->app.menus.open(p,false,"main",1,false));pause();check(main(()->InventoryPlan.same(ordinary,contents())),"Normal menus remain identical after pack load");act(()->app.menus.open(p,true,"example",1,false));pause();check(main(()->InventoryPlan.same(shopBefore,contents())),"Shop page remains identical after pack load");act(()->app.menus.confirm(p,new Menus.Location(true,"example",1),product(),true,1,app.catalog.get().revision()));pause();check(main(()->InventoryPlan.same(sale,contents())),"Sale confirmation stays unchanged");
  open(1);check(main(()->menu().getInventory().getStack(37).get(DataComponentTypes.CUSTOM_MODEL_DATA).value()==8910406&&menu().getInventory().getStack(40).get(DataComponentTypes.CUSTOM_MODEL_DATA).value()==8910406&&menu().getInventory().getStack(43).get(DataComponentTypes.CUSTOM_MODEL_DATA).value()==8910406&&menu().getInventory().getStack(22).get(DataComponentTypes.CUSTOM_MODEL_DATA).value()==8910406),"Only loaded-pack footer and maximum carry scoped model marker");check(main(()->menu().getInventory().getStack(10).get(DataComponentTypes.CUSTOM_MODEL_DATA)==null),"Product never receives UI model marker");check(main(()->menu().getInventory().getStack(3).getName().getString().contains("-1")&&menu().getInventory().getStack(12).getName().getString().contains("-10")&&menu().getInventory().getStack(6).getName().getString().contains("+1")&&menu().getInventory().getStack(15).getName().getString().contains("+10")),"Minus column left and plus column right in requested order");click(6);check(quantity()==2,"Top right adds one");click(3);check(quantity()==1,"Top left removes one");open(1);check(main(()->PurchasePack.title(p).getString().contains("\ue000")),"Only purchase receives private background glyph");var packed=main(()->p.currentScreenHandler);click(PurchaseConfirmation.DELTAS[3]);check(quantity()==11&&main(()->p.currentScreenHandler==packed),"Packed quantity changes keep original screen");click(PurchaseConfirmation.CANCEL);check(balance().compareTo(new BigDecimal("10000"))==0,"Cancel does not debit");
  pack(PurchasePack.ID,ResourcePackStatusC2SPacket.Status.DECLINED);open(1);check(!main(()->PurchasePack.active(p)),"Declined pack falls back to organized vanilla layout");check(main(()->menu().getInventory().getStack(37).get(DataComponentTypes.CUSTOM_MODEL_DATA)==null&&menu().getInventory().getStack(22).get(DataComponentTypes.CUSTOM_MODEL_DATA)==null),"Fallback never uses private model marker");act(()->app.menus.open(p,false,"main",1,false));act(()->app.menus.open(p,true,"example",1,true));open(1);click(PurchaseConfirmation.DELTAS[3]);click(PurchaseConfirmation.BACK);check(main(()->menu().getInventory().size()==27&&menu().getInventory().getStack(11).isOf(Items.STONE)),"Back retains parent shop page");click(18);check(main(()->menu().getInventory().getStack(11).isOf(Items.EMERALD)),"History survives simplified confirmation updates");
  passed=true;
 }catch(Throwable e){error=e.toString();ZorykaiMenus.LOG.error("Purchase checks failed",e);}finally{
  try{if(!originalShop.isEmpty())Files.writeString(ZorykaiMenus.ROOT.resolve("shops/example.json"),originalShop);Files.writeString(Path.of("purchase-results.json"),GSON.toJson(Map.of("passed",passed,"checks",checks,"message",error,"assertions",assertions)));}catch(Exception e){e.printStackTrace();}
  if(passed){act(()->{app.catalog.reload(app.server,true);app.server.getCommandManager().executeWithPrefix(app.server.getCommandSource(),"zcheck");});done=true;}else app.server.execute(()->app.server.stop(false));
 }}
}
