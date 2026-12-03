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
 public static final int PRODUCT=10,UNIT=3,BALANCE=6,VIP=12,TOTAL=15,AFTER=21,DETAILS=24,QUANTITY=40;
 public static final int[] QUICK={27,29,31,32},DELTAS={36,38,41,43};
 public static final int MAXIMUM=34,BACK=45,CONFIRM=48,CANCEL=51;
 private final ZorykaiMenus app;private final ServerPlayerEntity player;private final Menus.Location parent;private final JsonObject product;private final long revision;
 private LockedMenu screen;private int quantity,selectedQuick=-1,quoteRevision;private long renderedSelection=-1;private long selection;private boolean balancePending,submitted;private BigDecimal balance;private PriceEngine.Quote quote;
 private PurchaseConfirmation(ZorykaiMenus app,ServerPlayerEntity player,Menus.Location parent,JsonObject product,int quantity,long revision){this.app=app;this.player=player;this.parent=parent;this.product=product.deepCopy();this.revision=revision;select(quantity);int[] values={1,16,32,64};for(int i=0;i<values.length;i++)if(this.quantity==values[i])selectedQuick=i;}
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
 private void select(long requested){quantity=PurchaseQuantity.clamp(requested,app.pricing.limit(product));quote=app.pricing.quote(player,parent.id(),app.catalog.get().shops().get(parent.id()),product,false,quantity);selection++;}
 private void choose(long requested,int marker){if(!valid())return;select(requested);selectedQuick=marker;render();}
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
     var unit=ItemsJson.read(player.getServer(),obj(product,"item"));int limit=app.pricing.limit(product),capacity=InventoryPlan.capacity(player.getInventory().main,unit,limit);
     int max=PriceEngine.maximum(value,capacity,limit,n->app.pricing.quote(player,parent.id(),app.catalog.get().shops().get(parent.id()),product,false,n).total());
     if(max==0){app.literal(player,"<yellow>Sem saldo ou espaço para uma unidade. Nenhuma cobrança foi feita.");render();return;}select(max);selectedQuick=4;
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
 private void group(int start,int length,ItemStack icon,IntConsumer action){
  screen.button(start,icon,action);
  for(int i=1;i<length;i++)screen.button(start+i,ItemStack.EMPTY,action);
 }
 private void info(int slot,Item icon,String name,String value,List<String> extra){var lore=new ArrayList<String>();lore.add("<white>"+value);lore.addAll(extra);group(slot,3,button(icon,"<blue><bold>"+name+": <white>"+value,lore,false),null);}
 private void render(){
  if(player.currentScreenHandler!=screen)return;screen.reset();
  var item=ItemsJson.read(player.getServer(),obj(product,"item"));
  var lore=List.of("<gray>Quantidade selecionada: <white>"+quantity,"<gray>Preço original: <white>$"+Texts.money(quote.originalUnit()),"<gray>Preço unitário com desconto: <white>$"+Texts.money(quote.effectiveUnit()),"<gray>Desconto VIP: <white>"+Texts.money(quote.discountPercent())+"%","<gray>Total: <white>$"+Texts.money(quote.total()),"<gray>Saldo atual: <white>$"+Texts.money(balance),"<gray>Saldo estimado após compra: <white>$"+Texts.money(balance==null?null:balance.subtract(quote.total())),"<gray>Selecionar quantidade não cobra.","<gray>O débito só ocorre em Confirmar compra.");
  var display=item.copyWithCount(Math.min(quantity,item.getMaxCount()));
  // Preserve every product component; only this detached display copy receives presentation name/lore.
  display.set(DataComponentTypes.CUSTOM_NAME,Texts.text(str(product,"name",item.getName().getString()),player,balance));display.set(DataComponentTypes.LORE,new LoreComponent(lore.stream().map(v->Texts.text(v,player,balance)).toList()));screen.button(PRODUCT,display,null);
  info(UNIT,Items.GOLD_INGOT,"Preço unitário","$"+Texts.money(quote.effectiveUnit()),List.of("<gray>Original: $"+Texts.money(quote.originalUnit())));
  info(BALANCE,Items.EMERALD,"Saldo atual","$"+Texts.money(balance),List.of("<gray>Consultado na economia, sem débito."));
  info(VIP,Items.DIAMOND,"Desconto VIP",Texts.money(quote.discountPercent())+"%",List.of("<gray>Economia total: $"+Texts.money(quote.savings())));
  info(TOTAL,Items.GOLD_NUGGET,"Preço total","$"+Texts.money(quote.total()),List.of("<gray>Valor a confirmar para "+quantity+" unidade(s)."));
  info(AFTER,Items.EMERALD,"Saldo estimado após compra","$"+Texts.money(balance==null?null:balance.subtract(quote.total())),List.of("<gray>Estimativa; o débito valida o saldo real."));
  info(DETAILS,Items.PAPER,"Quantidade selecionada",Integer.toString(quantity),List.of("<gray>Limite do produto: "+app.pricing.limit(product),"<gray>Passe o mouse nos indicadores para ver valores."));
  int[] quick={1,16,32,64};int[] lengths={2,2,1,2};
  for(int i=0;i<4;i++){int n=quick[i],marker=i;int q=PurchaseQuantity.clamp(n,app.pricing.limit(product));var icon=button(Items.PAPER,"<blue><bold>x"+n,List.of("<gray>Seleciona "+q+" unidade(s), respeitando o limite.","<gray>Nenhuma cobrança até confirmar.",selectedQuick==i?"<aqua>Quantidade atual":"<gray>Clique para selecionar"),selectedQuick==i);icon.setCount(Math.min(n,64));group(QUICK[i],lengths[i],icon,b->choose(n,marker));}
  group(MAXIMUM,2,button(Items.CHEST,"<blue><bold>Comprar máximo",List.of("<gray>Considera saldo, desconto VIP, limite,","<gray>espaço, pilhas e componentes do produto.","<gray>Seleciona sem comprar. Confirme depois."),selectedQuick==4),b->requestBalance(true));
  int[] deltas={-10,-1,1,10};
  for(int i=0;i<4;i++){int delta=deltas[i];var ball=registered(delta<0?"cobblemon:poke_ball":"cobblemon:friend_ball",delta<0?Items.RED_DYE:Items.LIME_DYE);group(DELTAS[i],2,button(ball,"<white><bold>"+(delta>0?"+":"")+delta,List.of("<gray>Altera a quantidade sem fechar a tela.","<gray>Mínimo 1; máximo "+app.pricing.limit(product)),false),b->choose((long)quantity+delta,-1));}
  var count=button(registered("cobblemon:premier_ball",Items.PAPER),"<blue><bold>Quantidade: "+quantity,lore,false);count.setCount(quantity<=count.getMaxCount()?quantity:1);screen.button(QUANTITY,count,null);
  group(BACK,3,button(registered("cobblemon:eject_button",Items.ARROW),"<blue>Voltar",List.of("<gray>Volta à mesma página da loja.","<gray>Nenhuma cobrança."),false),b->{if(valid())app.menus.open(player,true,parent.id(),parent.page(),false);});
  group(CONFIRM,3,button(Items.LIME_CONCRETE,"<green><bold>Confirmar compra",List.of("<white>"+quantity+" unidade(s) · $"+Texts.money(quote.total()),"<gray>Esta ação efetua o débito.","<gray>Saldo, preço, permissões e espaço serão validados."),false),b->{if(!valid())return;submitted=true;app.trades.submit(player,parent.id(),str(product,"id",""),false,quantity,revision,quote.total());if(player.currentScreenHandler==screen)submitted=false;});
  group(CANCEL,3,button(Items.RED_CONCRETE,"<red>Cancelar",List.of("<gray>Fecha sem comprar nem cobrar."),false),b->player.closeHandledScreen());
  screen.sendContentUpdates();
  if(renderedSelection!=selection){quoteRevision=screen.getRevision();renderedSelection=selection;}
 }
}
