package com.zorykai.menus.gui.purchase;
/** Selection only; never has access to an economy provider or player inventory. */
public final class PurchaseQuantity {
 private PurchaseQuantity(){}
 public static int clamp(long quantity,int limit){if(limit<1||limit>1000000)throw new IllegalArgumentException("Limite de compra inválido");return (int)Math.max(1,Math.min(limit,quantity));}
 public static int change(int quantity,int delta,int limit){return clamp((long)quantity+delta,limit);}
}
