package dev.fieldmed.client;

import com.raiiiden.fracturepoint.client.gui.GearScreen;
import com.raiiiden.fracturepoint.gear.GearMenu;
import dev.fieldmed.ExternalPocketLayout;
import dev.fieldmed.ExternalPockets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Native 3x3 crafting/FP storage menus with the same actual equipment pockets as KitMenu. */
final class TacticalExternalScreens {
    private TacticalExternalScreens(){}
    static void opening(ScreenEvent.Opening event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null)return;
        if(event.getNewScreen() instanceof CraftingScreen screen&&!(screen instanceof Table)
            &&ExternalPockets.of(screen.getMenu())!=null){
            event.setNewScreen(new Table(screen.getMenu(),mc.player.getInventory(),screen.getTitle()));
        }else if(dev.fieldmed.Pockets.FP)Bridge.opening(event,mc.player.getInventory());
    }

    private static void panels(GuiGraphics g,AbstractContainerMenu menu,int left,int top,int mx,int my){
        TacticalUi.panel(g,left,top,ExternalPocketLayout.LEFT_WIDTH,ExternalPocketLayout.HEIGHT);
        TacticalUi.panel(g,left+ExternalPocketLayout.RIGHT_X,top,ExternalPocketLayout.WIDTH-ExternalPocketLayout.RIGHT_X,ExternalPocketLayout.HEIGHT);
        for(Slot slot:menu.slots){
            int x=left+slot.x-1,y=top+slot.y-1;
            boolean active=slot.isActive();
            TacticalUi.cell(g,x,y,18,18,active&&mx>=x&&mx<x+18&&my>=y&&my<y+18,false,active);
        }
        ExternalPockets pockets=ExternalPockets.of(menu);
        if(pockets!=null&&(pockets.restricted()||!pockets.ready()&&KitClient.enabled())){
            for(int i=1;i<3;i++){
                int y=top+ExternalPocketLayout.headingY(i)-6;
                g.fill(left+186,y,left+ExternalPocketLayout.WIDTH-6,y+1,TacticalUi.EDGE);
            }
        }
    }

    private static void labels(GuiGraphics g,AbstractContainerMenu menu,Component title){
        var font=TacticalUi.font();
        g.drawString(font,font.plainSubstrByWidth(title.getString(),ExternalPocketLayout.LEFT_WIDTH-16),8,6,TacticalUi.INK,false);
        for(Slot slot:menu.slots){
            if(slot.container instanceof Inventory&&slot.getContainerSlot()==0){
                g.drawString(font,"Быстрый доступ",8,slot.y-12,TacticalUi.MUTED,false);
                break;
            }
        }
        ExternalPockets pockets=ExternalPockets.of(menu);
        if(pockets==null)return;
        if(pockets.restricted()||!pockets.ready()&&KitClient.enabled()){
            String[] names={"Бронежилет","Куртка","Штаны"};
            String[] icons={"vest","jacket","pants"};
            for(int visual=0;visual<3;visual++){
                int y=ExternalPocketLayout.headingY(visual),color=pockets.available(2-visual)?TacticalUi.INK:TacticalUi.MUTED;
                TacticalUi.icon(g,icons[visual],188,y,12,color);
                g.drawString(font,names[visual],205,y+2,color,false);
            }
        }else{
            TacticalUi.icon(g,"backpack",188,11,12,TacticalUi.MUTED);
            g.drawString(font,"Инвентарь",205,13,TacticalUi.INK,false);
        }
    }
    private static final class Table extends CraftingScreen implements ExternalPocketLayout.TacticalTable {
        Table(CraftingMenu menu,Inventory inv,Component title){
            super(menu,inv,title);
            imageWidth=ExternalPocketLayout.WIDTH;imageHeight=ExternalPocketLayout.HEIGHT;
        }
        @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
            panels(g,menu,leftPos,topPos,mx,my);
            TacticalUi.arrow(g,leftPos+104,topPos+43,TacticalUi.ACCENT);
        }
        @Override protected void renderLabels(GuiGraphics g,int mx,int my){labels(g,menu,title);}
    }
    private static final class Bridge {
        static void opening(ScreenEvent.Opening event,Inventory inv){
            if(event.getNewScreen() instanceof GearScreen screen&&!(screen instanceof Pack)
                &&ExternalPockets.of(screen.getMenu())!=null)
                event.setNewScreen(new Pack(screen.getMenu(),inv,screen.getTitle()));
        }
    }
    private static final class Pack extends GearScreen {
        Pack(GearMenu menu,Inventory inv,Component title){
            super(menu,inv,title);
            imageWidth=ExternalPocketLayout.WIDTH;imageHeight=ExternalPocketLayout.HEIGHT;
        }
        @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
            panels(g,menu,leftPos,topPos,mx,my);
            int max=menu.maxScrollRow();
            if(max>0){
                int x=leftPos+ExternalPocketLayout.LEFT_WIDTH-6,y=topPos+18,h=menu.visibleRows()*18;
                g.fill(x,y,x+4,y+h,TacticalUi.DARK);
                int pos=y+Math.round((h-12)*menu.scrollRow()/(float)max);
                g.fill(x,pos,x+4,pos+12,TacticalUi.ACCENT);
            }
        }
        @Override protected void renderLabels(GuiGraphics g,int mx,int my){labels(g,menu,title);}
        @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
            // Scrolling the clothing panel must not move backpack contents.
            return x>=leftPos&&x<leftPos+ExternalPocketLayout.LEFT_WIDTH&&super.mouseScrolled(x,y,dx,dy);
        }
    }
}
