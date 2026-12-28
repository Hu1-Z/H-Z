package dev.hz.undead;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class KeypadScreen extends AbstractContainerScreen<KeypadMenu> {
    private final Button[] numbers=new Button[12];
    private Button access,change,control,remove;
    KeypadScreen(KeypadMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=224;imageHeight=174;
    }
    private static Component tr(String s){return Component.translatable("gui.hzundead.lock."+s);}
    private Button button(int x,int y,int w,int h,Component label,int id){
        return addRenderableWidget(Button.builder(label,b->{
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
        }).bounds(leftPos+x,topPos+y,w,h).build());
    }
    @Override protected void init(){
        super.init();
        for(int i=1;i<=9;i++)numbers[i]=button(11+(i-1)%3*30,54+(i-1)/3*25,27,22,Component.literal(""+i),i);
        numbers[10]=button(11,129,27,22,Component.literal("←"),KeypadMenu.BACK);
        numbers[0]=button(41,129,27,22,Component.literal("0"),0);
        numbers[11]=button(71,129,27,22,Component.literal("OK"),KeypadMenu.ENTER);
        access=button(108,54,105,22,tr("access"),KeypadMenu.OPEN);
        change=button(108,79,105,22,tr("change"),KeypadMenu.CHANGE);
        control=button(108,104,105,22,tr("link"),KeypadMenu.CONTROL);
        remove=button(108,129,105,22,tr("remove"),KeypadMenu.REMOVE);
        refresh();
    }
    private void refresh(){
        boolean auth=menu.mode()==KeypadMenu.AUTH,manager=menu.flag(KeypadMenu.MANAGER);
        for(Button b:numbers)b.active=!auth&&(menu.mode()!=KeypadMenu.ENTRY||menu.cooldown()==0);
        access.active=auth;access.setMessage(menu.flag(KeypadMenu.DOOR)?tr("toggle"):tr("access"));
        change.active=auth&&manager;
        control.active=auth&&menu.flag(KeypadMenu.CONTROL_AVAILABLE);
        control.visible=menu.flag(KeypadMenu.DOOR);control.setMessage(menu.flag(KeypadMenu.LINKED)?tr("unlink"):tr("link"));
        remove.active=manager&&(auth||menu.mode()==KeypadMenu.SET);
        remove.setMessage(menu.status()==KeypadMenu.REMOVE_CONFIRM?tr("confirm_remove"):tr("remove"));
    }
    @Override public void containerTick(){super.containerTick();refresh();}
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF101416);
        g.fill(x+1,y+1,x+imageWidth-1,y+imageHeight-1,0xFF57636A);
        g.fill(x+3,y+3,x+imageWidth-3,y+imageHeight-3,0xFF22282C);
        g.fill(x+9,y+29,x+100,y+48,0xFF11191B);
        g.fill(x+10,y+30,x+99,y+47,0xFF364447);
        g.fill(x+103,y+29,x+104,y+152,0xFF51595D);
        g.fill(x+9,y+155,x+215,y+168,0xFF151B1E);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,10,8,0xFFE0E7E8,false);
        String indicator=menu.mode()==KeypadMenu.AUTH?"OK":"*".repeat(Math.max(0,Math.min(6,menu.count())))+"_";
        g.drawCenteredString(font,indicator,54,35,menu.mode()==KeypadMenu.AUTH?0xFF7FDD9C:0xFFDBE8DE);
        Component mode=tr(switch(menu.mode()){case KeypadMenu.SET->"set";case KeypadMenu.CONFIRM->"confirm";case KeypadMenu.AUTH->"granted";default->"enter";});
        g.drawString(font,mode,108,33,0xFFD8E1E3,false);
        Component msg=menu.mode()==KeypadMenu.ENTRY&&menu.cooldown()>0?
            Component.translatable("gui.hzundead.lock.cooldown",menu.cooldown()):
            tr(switch(menu.status()){case KeypadMenu.BAD_LENGTH->"bad_length";case KeypadMenu.WRONG->"wrong";case KeypadMenu.MISMATCH->"mismatch";
                case KeypadMenu.DENIED->"denied";case KeypadMenu.CONTROL_LIMIT->"control_limit";case KeypadMenu.REMOVE_CONFIRM->"remove_hint";
                case KeypadMenu.NOT_EMPTY->"not_empty";default->"hint";});
        g.drawCenteredString(font,msg,imageWidth/2,158,menu.status()!=0||menu.cooldown()>0?0xFFFFB57B:0xFFA8B5BA);
    }
}
