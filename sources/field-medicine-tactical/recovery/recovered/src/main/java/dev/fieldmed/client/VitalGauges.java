package dev.fieldmed.client;

import dev.fieldmed.Temperature;
import net.minecraft.client.gui.GuiGraphics;

/** Keep the original API used by thermal and medical screens. */
final class VitalGauges {
    static void thermometer(GuiGraphics g,int x,int y,int size,Temperature.Stage stage,boolean enabled){
        TacticalUi.temperature(g,x,y,size,stage,enabled);
    }
    static void bloodAt(GuiGraphics g,int x,int y,int amount){TacticalUi.blood(g,x,y,18,amount);}
    static void blood(GuiGraphics g,int amount){TacticalUi.blood(g,7,7,18,amount);}
}
