package com.zorykai.menus;
import com.zorykai.menus.gui.purchase.PurchaseQuantity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
class PurchaseQuantityTest {
 @ParameterizedTest @CsvSource({"1,1","16,16","32,32","64,64"})void quick(int requested,int expected){assertEquals(expected,PurchaseQuantity.clamp(requested,2304));}
 @ParameterizedTest @CsvSource({"32,-10,22","32,-1,31","32,1,33","32,10,42","1,-10,1","1,-1,1","64,10,64","64,1,64"})void delta(int initial,int delta,int expected){assertEquals(expected,PurchaseQuantity.change(initial,delta,64));}
 @Test void clampsQuickToProductLimit(){assertEquals(8,PurchaseQuantity.clamp(64,8));assertEquals(1,PurchaseQuantity.clamp(Long.MIN_VALUE,64));assertEquals(64,PurchaseQuantity.clamp(Long.MAX_VALUE,64));assertThrows(IllegalArgumentException.class,()->PurchaseQuantity.clamp(1,0));}
}
