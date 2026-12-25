package dev.fieldmed.client;

import com.raiiiden.fracturepoint.client.gui.GearScreen;
import com.raiiiden.fracturepoint.gear.GearMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Restyle only: preserve the original menus, recipe book, scroll and vanilla drag handling. */
final class TacticalExternalScreens {
    private TacticalExternalScreens(){}
    static void opening(ScreenEvent.Opening event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null)return;
        if(event.getNewScreen() instanceof CraftingScreen screen&&!(screen instanceof Table)){
            event.setNewScreen(new Table(screen.getMenu(),mc.player.getInventory(),screen.getTitle()));
        }else if(dev.fieldmed.Pockets.FP)Bridge.opening(event,mc.player.getInventory());
    }
    private static void slot(GuiGraphics g,Slot slot,int left,int top,int mx,int my){
        int x=left+slot.x-1,y=top+slot.y-1;
        TacticalUi.cell(g,x,y,18,18,mx>=x&&mx<x+18&&my>=y&&my<y+18,false,slot.isActive());
    }
    private static final class Table extends CraftingScreen {
        Table(CraftingMenu menu,Inventory inv,Component title){super(menu,inv,title);}
        @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
            TacticalUi.panel(g,leftPos,topPos,imageWidth,imageHeight);
            for(Slot slot:menu.slots)TacticalExternalScreens.slot(g,slot,leftPos,topPos,mx,my);
            TacticalUi.arrow(g,leftPos+104,topPos+43,TacticalUi.ACCENT);
        }
        @Override protected void renderLabels(GuiGraphics g,int mx,int my){
            g.drawString(font,title,titleLabelX,titleLabelY,TacticalUi.INK,false);
            g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,TacticalUi.INK,false);
        }
    }
    private static final class Bridge {
        static void opening(ScreenEvent.Opening event,Inventory inv){
            if(event.getNewScreen() instanceof GearScreen screen&&!(screen instanceof Pack))
                event.setNewScreen(new Pack(screen.getMenu(),inv,screen.getTitle()));
        }
    }
    private static final class Pack extends GearScreen {
        Pack(GearMenu menu,Inventory inv,Component title){super(menu,inv,title);}
        @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
            TacticalUi.panel(g,leftPos,topPos,imageWidth,imageHeight);
            for(Slot slot:menu.slots)TacticalExternalScreens.slot(g,slot,leftPos,topPos,mx,my);
            int max=menu.maxScrollRow();
            if(max>0){
                int x=leftPos+imageWidth-6,y=topPos+18,h=menu.visibleRows()*18;
                g.fill(x,y,x+4,y+h,TacticalUi.DARK);
                int pos=y+Math.round((h-12)*menu.scrollRow()/(float)max);
                g.fill(x,pos,x+4,pos+12,TacticalUi.ACCENT);
            }
        }
        @Override protected void renderLabels(GuiGraphics g,int mx,int my){
            g.drawString(font,title,titleLabelX,titleLabelY,TacticalUi.INK,false);
            g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,TacticalUi.INK,false);
        }
    }
}
