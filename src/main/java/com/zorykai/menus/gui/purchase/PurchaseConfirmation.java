package com.zorykai.menus.gui.purchase;
import com.google.gson.JsonObject;
import com.zorykai.menus.ZorykaiMenus;
import com.zorykai.menus.gui.*;
import com.zorykai.menus.pricing.PriceEngine;
import com.zorykai.menus.shops.InventoryPlan;
import com.zorykai.menus.util.ItemsJson;
import com.zorykai.menus.placeholders.Texts;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.item.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.IntConsumer;
import static com.zorykai.menus.config.Json.*;
/** Purchase-only presentation. All financial side effects still pass through the existing Trades journal. */
public final class PurchaseConfirmation {
 private static final Map<UUID,PurchaseConfirmation> ACTIVE=new HashMap<>();
 public static final int PRODUCT=10,MAXIMUM=22,BACK=43,CONFIRM=37,CANCEL=40;
 public static final int[] DELTAS={12,3,6,15};
 private final ZorykaiMenus app;private final ServerPlayerEntity player;private final Menus.Location parent;private final JsonObject product;private final long revision;
 private LockedMenu screen;private int quantity,quoteRevision;private long renderedSelection=-1;private long selection;private boolean balancePending,submitted,maximumSelected;private BigDecimal balance;private PriceEngine.Quote quote;
 private PurchaseConfirmation(ZorykaiMenus app,ServerPlayerEntity player,Menus.Location parent,JsonObject product,int quantity,long revision){this.app=app;this.player=player;this.parent=parent;this.product=product.deepCopy();this.revision=revision;select(quantity);}
 public static void open(ZorykaiMenus app,ServerPlayerEntity player,Menus.Location parent,JsonObject product,int quantity,long revision){
  var state=new PurchaseConfirmation(app,player,parent,product,quantity,revision);
  player.openHandledScreen(new SimpleNamedScreenHandlerFactory((sync,inv,p)->state.screen=new LockedMenu(sync,inv,player,6),PurchasePack.title(player)));
  ACTIVE.put(player.getUuid(),state);state.screen.closeAction=()->ACTIVE.remove(player.getUuid(),state);
  state.screen.refreshAction=state::refresh;state.render();state.requestBalance(false);
 }
 public static boolean acceptClick(ServerPlayerEntity player,int sync,int revision){
  var state=ACTIVE.get(player.getUuid());if(state==null||player.currentScreenHandler!=state.screen||sync!=state.screen.syncId)return true;
  if(revision<state.quoteRevision||revision>state.screen.getRevision()){
   state.screen.syncState();state.app.literal(player,"<yellow>A seleção foi atualizada. Confira a quantidade e confirme novamente.");return false;
  }
  return true;
 }
 public static void forget(UUID id){ACTIVE.remove(id);}
 public static void clear(){ACTIVE.clear();}
 private boolean valid(){
  if(player.currentScreenHandler!=screen||submitted)return false;
  if(app.catalog.get().revision()!=revision){player.closeHandledScreen();app.literal(player,"<yellow>A configuração mudou. Abra a loja novamente.");return false;}
  try{app.trades.validateAccess(player,app.catalog.get().shops().get(parent.id()),product,false);return true;}
  catch(RuntimeException e){app.message(player,"denied",Map.of());return false;}
 }
 private void select(long requested){quantity=PurchaseQuantity.clamp(requested,Math.min(64,app.pricing.limit(product)));quote=app.pricing.quote(player,parent.id(),app.catalog.get().shops().get(parent.id()),product,false,quantity);selection++;}
 private void choose(long requested){if(!valid())return;select(requested);maximumSelected=false;render();}
 private void refresh(){if(valid())requestBalance(false);}
 private void requestBalance(boolean maximum){
  if(!valid()||(!maximum&&balancePending))return;
  if(maximum)selection++;
  long requested=selection;balancePending=true;
  app.economy.balance(player.getUuid()).whenComplete((value,error)->player.getServer().execute(()->{
   balancePending=false;if(!valid())return;
   balance=error==null?value:null;
   if(maximum&&requested==selection){
    if(error!=null){app.literal(player,"<red>Não foi possível consultar o saldo. Nenhuma cobrança foi feita.");render();return;}
    try{
     var unit=ItemsJson.read(player.getServer(),obj(product,"item"));int limit=Math.min(64,app.pricing.limit(product)),capacity=InventoryPlan.capacity(player.getInventory().main,unit,limit);
     int max=PriceEngine.maximum(value,capacity,limit,n->app.pricing.quote(player,parent.id(),app.catalog.get().shops().get(parent.id()),product,false,n).total());
     if(max==0){app.literal(player,"<yellow>Sem saldo ou espaço para uma unidade. Nenhuma cobrança foi feita.");render();return;}select(max);maximumSelected=true;
    }catch(RuntimeException e){app.literal(player,"<red>Compra máxima indisponível. Nenhuma cobrança foi feita.");}
   }
   render();
  }));
 }
 private Item registered(String id,Item fallback){var key=Identifier.tryParse(id);return key!=null&&Registries.ITEM.containsId(key)?Registries.ITEM.get(key):fallback;}
 private ItemStack button(Item item,String name,List<String> lore,boolean glow){
  var spec=new JsonObject();spec.addProperty("id",Registries.ITEM.getId(item).toString());var stack=app.menus.icon(player,spec,name,lore,balance);
  if(glow)stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE,true);return stack;
 }
 private void group(int start,int length,int iconSlot,ItemStack icon,IntConsumer action){
  for(int i=0;i<length;i++)screen.button(start+i,start+i==iconSlot?icon:ItemStack.EMPTY,action);
 }
 private ItemStack shifted(ItemStack icon){
  if(PurchasePack.active(player))icon.set(DataComponentTypes.CUSTOM_MODEL_DATA,new CustomModelDataComponent(8910406));return icon;
 }
 private void action(int first,ItemStack icon,IntConsumer callback){
  shifted(icon);
  for(int row=4;row<=5;row++)for(int col=first;col<first+3;col++)screen.button(row*9+col,ItemStack.EMPTY,callback);
  screen.button(36+first+1,icon,callback);
 }
 private void render(){
  if(player.currentScreenHandler!=screen)return;screen.reset();
  var item=ItemsJson.read(player.getServer(),obj(product,"item"));
  var lore=List.of("<gray>Quantidade selecionada: <white>"+quantity,"<gray>Preço original: <white>$"+Texts.money(quote.originalUnit()),"<gray>Preço unitário com desconto: <white>$"+Texts.money(quote.effectiveUnit()),"<gray>Desconto VIP: <white>"+Texts.money(quote.discountPercent())+"%","<gray>Total: <white>$"+Texts.money(quote.total()),"<gray>Saldo atual: <white>$"+Texts.money(balance),"<gray>Saldo estimado após compra: <white>$"+Texts.money(balance==null?null:balance.subtract(quote.total())),"<gray>Selecionar quantidade não cobra.","<gray>O débito só ocorre em Confirmar compra.");
  var display=item.copyWithCount(quantity);
  // Detached, locked display copy: its count is the order quantity, not a deliverable stack.
  // Real delivery still uses InventoryPlan and legal native stack sizes, never this display copy.
  display.set(DataComponentTypes.CUSTOM_NAME,Texts.text(str(product,"name",item.getName().getString()),player,balance));display.set(DataComponentTypes.LORE,new LoreComponent(lore.stream().map(v->Texts.text(v,player,balance)).toList()));screen.button(PRODUCT,display,null);

  group(21,6,MAXIMUM,shifted(button(Items.CHEST,"<blue><bold>Comprar máximo",List.of("<gray>Considera saldo, desconto VIP, limite,","<gray>espaço, pilhas e componentes do produto.","<gray>Seleciona sem comprar. Confirme depois."),maximumSelected)),b->requestBalance(true));
  int[] deltas={-10,-1,1,10};
  for(int i=0;i<4;i++){int delta=deltas[i];var ball=registered(delta<0?"cobblemon:poke_ball":"cobblemon:friend_ball",delta<0?Items.RED_DYE:Items.LIME_DYE);group(DELTAS[i],3,DELTAS[i],button(ball,"<white><bold>"+(delta>0?"+":"")+delta,List.of("<gray>Altera a quantidade sem fechar a tela.","<gray>Mínimo 1; máximo "+Math.min(64,app.pricing.limit(product))),false),b->choose((long)quantity+delta));}
  action(6,button(registered("cobblemon:eject_button",Items.ARROW),"<blue>Voltar",List.of("<gray>Volta à mesma página da loja.","<gray>Nenhuma cobrança."),false),b->{if(valid())app.menus.open(player,true,parent.id(),parent.page(),false);});
  action(0,button(Items.LIME_CONCRETE,"<green><bold>Confirmar compra",List.of("<white>"+quantity+" unidade(s) · $"+Texts.money(quote.total()),"<gray>Esta ação efetua o débito.","<gray>Saldo, preço, permissões e espaço serão validados."),false),b->{if(!valid())return;submitted=true;app.trades.purchaseKeepingOpen(player,parent.id(),str(product,"id",""),quantity,revision,quote.total(),()->{if(player.currentScreenHandler!=screen)return;submitted=false;if(!valid())return;select(quantity);render();requestBalance(false);});});
  action(3,button(Items.RED_CONCRETE,"<red>Cancelar",List.of("<gray>Fecha sem comprar nem cobrar."),false),b->player.closeHandledScreen());
  screen.sendContentUpdates();
  if(renderedSelection!=selection){quoteRevision=screen.getRevision();renderedSelection=selection;}
 }
}
