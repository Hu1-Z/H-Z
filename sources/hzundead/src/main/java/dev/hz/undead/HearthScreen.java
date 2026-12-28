package dev.hz.undead;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class HearthScreen extends AbstractContainerScreen<HearthMenu> {
    HearthScreen(HearthMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=176;imageHeight=200;inventoryLabelY=103;
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        graphics.fill(x,y,x+imageWidth,y+imageHeight,0xFF25292D);
        graphics.fill(x+1,y+1,x+imageWidth-1,y+imageHeight-1,0xFFC6C6C6);
        graphics.fill(x+5,y+5,x+imageWidth-5,y+imageHeight-5,0xFF8B8B8B);
        graphics.fill(x+7,y+7,x+imageWidth-7,y+imageHeight-7,0xFFC6C6C6);
        for(var slot:menu.slots){
            int sx=x+slot.x-1,sy=y+slot.y-1;
            graphics.fill(sx,sy,sx+18,sy+18,0xFF373737);
            graphics.fill(sx+1,sy+1,sx+17,sy+17,0xFF8B8B8B);
        }
        int bx=x+8,by=y+61,bw=160,bh=7;
        graphics.fill(bx-1,by-1,bx+bw+1,by+bh+1,0xFF555555);
        graphics.fill(bx,by,bx+bw,by+bh,0xFF303030);
        int duration=menu.burnDuration(),remaining=menu.burnRemaining();
        if(duration>0&&remaining>0){
            int width=(int)Math.round(bw*Math.min(1.0,remaining/(double)duration));
            graphics.fill(bx,by,bx+width,by+bh,0xFFE0A33C);
        }
    }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY){
        graphics.drawString(font,title,8,7,0xFF404040,false);
        Component fuel=Component.literal("Топливо");
        graphics.drawString(font,fuel,imageWidth-8-font.width(fuel),7,0xFF404040,false);
        int remaining=menu.burnRemaining(),duration=menu.burnDuration(),total=menu.totalFuelTicks();
        String current=remaining>0?formatTime(remaining)+" / "+formatTime(duration):"нет";
        graphics.drawString(font,Component.literal("Горение: "+current),8,49,0xFF303030,false);
        graphics.drawString(font,Component.literal("Запас: "+formatTime(total)),8,72,0xFF303030,false);
        graphics.drawString(font,Component.translatable("gui.hzundead.hearth.security",menu.controlCount(),menu.safeCount()),8,85,0xFF303030,false);
        graphics.drawString(font,Component.translatable("container.inventory"),8,103,0xFF404040,false);
    }
    private static String formatTime(int ticks){
        int seconds=Math.max(0,(ticks+19)/20),hours=seconds/3600,minutes=(seconds%3600)/60,secs=seconds%60;
        return hours>0?String.format(java.util.Locale.ROOT,"%d:%02d:%02d",hours,minutes,secs)
            :String.format(java.util.Locale.ROOT,"%d:%02d",minutes,secs);
    }
}
