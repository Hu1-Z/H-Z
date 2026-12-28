package dev.hz.undead;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class SafeScreen extends AbstractContainerScreen<SafeMenu> {
    SafeScreen(SafeMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=19+menu.rows()*18+14+76+7;
        inventoryLabelY=19+menu.rows()*18+3;
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF101416);
        g.fill(x+1,y+1,x+imageWidth-1,y+imageHeight-1,0xFF606C72);
        g.fill(x+3,y+3,x+imageWidth-3,y+imageHeight-3,0xFF22282C);
        for(var slot:menu.slots){
            int sx=x+slot.x-1,sy=y+slot.y-1;
            g.fill(sx,sy,sx+18,sy+18,0xFF596469);
            g.fill(sx+1,sy+1,sx+17,sy+17,0xFF151C20);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,8,7,0xFFE0E7E8,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0xFFB4C0C4,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        super.render(g,mx,my,partial);renderTooltip(g,mx,my);
    }
}
