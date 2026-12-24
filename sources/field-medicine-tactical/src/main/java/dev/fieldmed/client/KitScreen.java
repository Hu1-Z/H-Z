package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.api.item.IGun;
import dev.fieldmed.KitAccessorySlots;
import dev.fieldmed.KitMenu;
import dev.fieldmed.Pockets;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;

final class KitScreen extends Screen implements MenuAccess<KitMenu> {
    static final int WIDTH=TacticalLayout.WIDTH;
    private static final int RADIUS=53;
    private static boolean nextCraft;
    private final KitMenu menu;
    private final GunPreview[] previews={new GunPreview(),new GunPreview(),new GunPreview()};
    private final List<Area> areas=new ArrayList<>();
    private boolean reserve,craft;
    private int page,mx,my,left,top,heightUnits;
    private float scale;
    private Area pending;
    private ItemStack pendingOriginal=ItemStack.EMPTY;
    private double pressX,pressY;
    private boolean dragging;
    private Wheel wheel;

    KitScreen(KitMenu menu,Inventory inventory,Component title){
        super(title);this.menu=menu;this.craft=nextCraft;nextCraft=false;
    }
    static void requestCraft(boolean craft){nextCraft=craft;}
    static float screenScale(int w,int h){return TacticalLayout.scale(w,h,TacticalUi.panelHeight());}
    static int screenTop(int h,float s){return TacticalLayout.top(h,TacticalUi.panelHeight(),s);}
    @Override public KitMenu getMenu(){return menu;}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){if(minecraft.player!=null)minecraft.player.closeContainer();}
    @Override public void tick(){
        if(minecraft.player==null||minecraft.player.containerMenu!=menu)minecraft.setScreen(null);
    }
    @Override protected void init(){
        heightUnits=TacticalUi.panelHeight();
        scale=TacticalLayout.scale(width,height,heightUnits);
        left=TacticalLayout.left(width,scale);top=TacticalLayout.top(height,heightUnits,scale);
        wheel=null;pending=null;dragging=false;
    }
    private void mouse(double x,double y){
        mx=TacticalLayout.local(x,left,scale);my=TacticalLayout.local(y,top,scale);
    }
    private Slot slot(int i){return menu.getSlot(i);}
    private ItemStack stack(int i){return slot(i).getItem();}
    private boolean active(int i){return i>=0&&i<menu.slots.size()&&slot(i).isActive();}
    private void text(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c,false);}
    private Area add(GuiGraphics g,int x,int y,int w,int h,int id,String action,String hint,boolean selected,boolean enabled){
        Area a=new Area(x,y,w,h,id,action,hint,enabled);
        TacticalUi.cell(g,x,y,w,h,a.inside(mx,my)&&wheel==null,selected,enabled);
        areas.add(a);return a;
    }
    private void button(GuiGraphics g,int x,int y,int w,int h,String action,String label,String icon){
        add(g,x,y,w,h,-1,action,label,false,true);
        if(!icon.isEmpty())TacticalUi.icon(g,icon,x+2,y+(h-14)/2,14,TacticalUi.MUTED);
        if(!label.isEmpty())text(g,font.plainSubstrByWidth(label,w-(icon.isEmpty()?4:20)),x+(icon.isEmpty()?2:18),y+(h-8)/2,TacticalUi.INK);
    }
    private void cell(GuiGraphics g,int id,int x,int y,int size,String ghost,String hint){
        boolean enabled=active(id);
        boolean selected=id>=36&&id<45&&minecraft.player.getInventory().selected==id-36;
        add(g,x,y,size,size,id,"",hint,selected,enabled);
        ItemStack item=stack(id);
        if(!item.isEmpty()){
            int itemSize=size==18?16:24;
            TacticalUi.item(g,item,x+(size-itemSize)/2,y+(size-itemSize)/2,itemSize);
        }else if(!ghost.isEmpty()){
            int iconSize=size==18?12:size-8;
            TacticalUi.icon(g,ghost,x+(size-iconSize)/2,y+(size-iconSize)/2,iconSize,enabled?TacticalUi.GHOST:0xFF39494D);
        }else if(!enabled){
            g.fill(x+7,y+8,x+11,y+9,TacticalUi.EDGE);
        }
    }
    private void weapon(GuiGraphics g,int number,int x,int y,int w,int h,String icon){
        int id=35+number;
        add(g,x,y,w,h,id,"",number==3?"Кобура":number==1?"На спине":"На ремне",minecraft.player.getInventory().selected==number-1,true);
        text(g,Integer.toString(number),x+3,y+3,TacticalUi.MUTED);
        ItemStack item=stack(id);
        if(item.isEmpty()){
            int size=Math.min(h-4,w-8);
            TacticalUi.icon(g,icon,x+(w-size)/2,y+(h-size)/2,size,TacticalUi.GHOST);
        }else if(item.getItem() instanceof IGun gun){
            int pw=Pockets.pistol(item)?Math.min(w-8,34):w-10;
            if(!previews[number-1].draw(g,item,x+(w-pw)/2,y+2,pw,h-4))
                TacticalUi.item(g,item,x+w/2-9,y+3,18);
            String ammo=Integer.toString(gun.getCurrentAmmoCount(item));
            text(g,ammo,x+w-font.width(ammo)-3,y+h-10,TacticalUi.ACCENT);
        }else TacticalUi.item(g,item,x+w/2-8,y+(h-16)/2,16);
    }
    private void gear(GuiGraphics g){
        TacticalUi.panel(g,0,23,126,202);
        cell(g,KitAccessorySlots.MASK,44,28,32,"mask","Маска");
        cell(g,5,80,28,32,"helmet","Голова");
        cell(g,KitAccessorySlots.BACKPACK,8,64,32,"backpack","Рюкзак");
        cell(g,6,44,64,32,"vest","Бронежилет");
        cell(g,KitAccessorySlots.UNIFORM,80,64,32,"jacket","Куртка");
        cell(g,KitAccessorySlots.BELT,44,100,32,"belt","Пояс");
        cell(g,7,80,100,32,"pants","Штаны");
        cell(g,8,80,136,32,"boots","Ботинки");
        cell(g,45,8,136,32,"hand","Вторая рука");
        add(g,8,100,32,32,-1,"curios","Дополнительная экипировка",false,true);
        TacticalUi.icon(g,"accessory",14,106,20,TacticalUi.GHOST);
        weapon(g,2,8,172,80,24,"rifle");
        weapon(g,3,92,172,24,24,"pistol");
        weapon(g,1,8,199,108,24,"rifle");
    }
    private void pockets(GuiGraphics g){
        TacticalUi.panel(g,129,23,74,202);
        String[] icons={"vest","jacket","pants"};
        String[] hints={"Бронежилет","Куртка","Штаны"};
        for(int group=0;group<3;group++){
            int y=28+group*65;
            TacticalUi.icon(g,icons[group],135,y,10,menu.available(2-group)?TacticalUi.ACCENT:TacticalUi.MUTED);
            text(g,font.plainSubstrByWidth(hints[group],54),147,y+1,TacticalUi.MUTED);
            for(int i=0;i<9;i++){
                int id=TacticalLayout.pocketIndex(group,i),x=139+i%3*18,yy=y+11+i/3*18;
                if(menu.available(2-group))cell(g,id,x,yy,18,"","");
                else{
                    TacticalUi.cell(g,x,yy,18,18,false,false,false);
                    g.fill(x+7,yy+8,x+11,yy+9,TacticalUi.EDGE);
                }
            }
        }
    }
    private boolean overflow(){
        for(int i=154;i<181;i++)if(slot(i).hasItem())return true;
        return false;
    }
    private void side(GuiGraphics g){
        int x=210;
        int sideHeight=craft&&!menu.looting()?92:menu.looting()||reserve||!menu.restricted()?202:stack(KitAccessorySlots.BACKPACK).isEmpty()?(overflow()?66:38):120;
        TacticalUi.panel(g,206,23,118,sideHeight);
        if(craft&&!menu.looting()){
            TacticalUi.icon(g,"craft",x+5,31,14,TacticalUi.ACCENT);
            for(int i=0;i<4;i++)cell(g,i+1,x+6+i%2*18,52+i/2*18,18,"","");
            text(g,"→",x+49,67,TacticalUi.MUTED);
            cell(g,0,x+72,61,18,"","");
            return;
        }
        if(menu.looting()&&!reserve||reserve||!menu.restricted()){
            boolean isLoot=menu.looting()&&!reserve;
            int first=isLoot?46:154,count=isLoot?108:27,per=45,pages=(count+per-1)/per;
            page=Math.max(0,Math.min(page,pages-1));
            TacticalUi.icon(g,isLoot?"loot":"backpack",x+2,29,12,TacticalUi.MUTED);
            text(g,isLoot?"Трофеи":"Запас",x+17,31,TacticalUi.MUTED);
            for(int i=0;i<per&&page*per+i<count;i++)cell(g,first+page*per+i,x+9+i%5*18,43+i/5*18,18,"","");
            if(pages>1){
                button(g,x+3,207,24,15,"prev","‹","");
                text(g,(page+1)+"/"+pages,x+48,211,TacticalUi.MUTED);
                button(g,x+83,207,24,15,"next","›","");
            }
            if(menu.looting()&&(overflow()||reserve||!menu.restricted()))
                button(g,x+73,26,34,15,"reserve",reserve?"Лут":"Зап.","");
            else if(reserve&&menu.restricted())
                button(g,x+73,26,34,15,"reserve","Назад","");
            return;
        }
        button(g,x+3,32,108,24,"pack","Рюкзак","backpack");
        if(overflow())button(g,x+3,60,108,22,"reserve","Запас","loot");
        // No fabricated storage cells: the backpack opens its own real Fracture Point menu.
        ItemStack backpack=stack(KitAccessorySlots.BACKPACK);
        if(!backpack.isEmpty()){
            TacticalUi.item(g,backpack,x+41,94,30);
            text(g,font.plainSubstrByWidth(backpack.getHoverName().getString(),106),x+3,128,TacticalUi.MUTED);
        }
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        if(minecraft.player==null)return;
        if(heightUnits!=TacticalUi.panelHeight())init();
        mouse(mouseX,mouseY);areas.clear();
        g.fill(0,0,width,height,0x70060B0D);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(scale,scale,1);
        TacticalUi.tabs(g,0,0,craft&&!menu.looting()?4:0,mx,my);
        button(g,304,0,20,20,"close","×","");
        gear(g);pockets(g);side(g);
        int hotY=heightUnits-20;
        TacticalUi.panel(g,71,hotY-2,182,22);
        for(int i=0;i<9;i++)cell(g,36+i,73+i*20,hotY,18,"","");
        if(wheel!=null)drawWheel(g);
        g.pose().popPose();
        ItemStack carried=menu.getCarried();
        if(!carried.isEmpty()){
            g.pose().pushPose();g.pose().translate(0,0,400);
            TacticalUi.item(g,carried,mouseX-8,mouseY-8,16);g.pose().popPose();
        }else if(wheel==null){
            Area a=hovered();
            if(a!=null){
                if(a.id>=0&&!stack(a.id).isEmpty())KitClient.tooltip(g,stack(a.id),mouseX,mouseY);
                else if(!a.hint.isEmpty())g.renderTooltip(font,Component.literal(a.hint+(a.enabled?"":" · слот недоступен")),mouseX,mouseY);
            }
        }
    }
    private Area hovered(){
        for(int i=areas.size()-1;i>=0;i--)if(areas.get(i).inside(mx,my))return areas.get(i);
        return null;
    }
    private void action(String action){
        switch(action){
            case "health" -> {onClose();minecraft.setScreen(new HealthScreen());}
            case "close" -> onClose();
            case "pack" -> {onClose();KitClient.send("pack");}
            case "reserve" -> {reserve=!reserve;page=0;craft=false;}
            case "prev" -> page=Math.max(0,page-1);
            case "next" -> page++;
            case "curios" -> {onClose();Links.open("curios");}
            default -> {}
        }
    }
    private void tab(int tab){
        if(tab==0||tab==4){craft=tab==4&&!menu.looting();reserve=false;page=0;return;}
        onClose();TacticalUi.navigate(tab,this);
    }
    private void click(int id,int button,ClickType type){
        if(minecraft.player!=null&&minecraft.gameMode!=null&&minecraft.player.containerMenu==menu)
            minecraft.gameMode.handleInventoryMouseClick(menu.containerId,id,button,type,minecraft.player);
    }
    private boolean special(int id){return id==5||id==6||id==KitAccessorySlots.MASK||id==KitAccessorySlots.BACKPACK;}
    private Option slotOption(int id,String name,String icon){
        return new Option(name,icon,"slot",id,active(id),stack(id));
    }
    private void openWheel(Area a){
        int id=a.id;ItemStack item=stack(id);
        List<Option> options;
        if(id==6){
            ItemStack back=TacticalGear.plate(item,false),front=TacticalGear.plate(item,true);
            options=List.of(new Option("Спина","plate","back",-1,!back.isEmpty(),back),
                slotOption(KitAccessorySlots.SHOULDERS,"Наплечники","shoulders"),
                new Option("Грудь","plate","front",-1,!front.isEmpty(),front));
        }else if(id==5){
            ItemStack goggles=TacticalGear.goggles(item);
            options=List.of(new Option("Очки","goggles","visor",-1,TacticalGear.visor(item),ItemStack.EMPTY),
                new Option("ПНВ","nvg","vision",-1,!goggles.isEmpty(),goggles));
        }else if(id==KitAccessorySlots.MASK){
            options=List.of(slotOption(KitAccessorySlots.DOGTAG,"Жетон","dogtag"),slotOption(id,"Маска","mask"));
        }else if(id==KitAccessorySlots.BACKPACK){
            options=List.of(new Option("Открыть","backpack","pack",-1,!item.isEmpty(),ItemStack.EMPTY),
                new Option("Перенос","move","move",id,!item.isEmpty()&&active(id),ItemStack.EMPTY),
                new Option("Взять","hand","slot",id,active(id),ItemStack.EMPTY));
        }else{
            options=List.of(new Option("Перенос","move","move",id,active(id),ItemStack.EMPTY),
                new Option("Бросить","drop","drop",id,active(id),ItemStack.EMPTY),
                new Option("Взять","hand","slot",id,active(id),ItemStack.EMPTY));
        }
        int cx=Math.max(RADIUS+2,Math.min(WIDTH-RADIUS-2,a.x+a.w+RADIUS+4));
        int cy=Math.max(RADIUS+23,Math.min(heightUnits-RADIUS-3,a.y+a.h/2));
        wheel=new Wheel(cx,cy,id,item.copy(),options);
    }
    private void drawWheel(GuiGraphics g){
        Wheel w=wheel;int n=w.options.size();
        int picked=TacticalLayout.sector(mx-w.x,my-w.y,n,RADIUS);
        g.pose().pushPose();g.pose().translate(0,0,250);
        g.flush();
        ring(g,w.x,w.y,0,RADIUS,0,Math.PI*2,TacticalUi.EDGE);
        for(int i=0;i<n;i++){
            double a=-Math.PI/2+i*Math.PI*2/n,b=-Math.PI/2+(i+1)*Math.PI*2/n;
            Option o=w.options.get(i);
            ring(g,w.x,w.y,10,RADIUS-1,a+.018,b-.018,!o.enabled?0xFF11191B:picked==i?0xFF36504F:0xFF1A292D);
        }
        ring(g,w.x,w.y,0,9,0,Math.PI*2,TacticalUi.DARK);
        g.flush();
        for(int i=0;i<n;i++){
            double angle=-Math.PI/2+(i+.5)*Math.PI*2/n;
            int x=w.x+(int)Math.round(Math.cos(angle)*32),y=w.y+(int)Math.round(Math.sin(angle)*30);
            Option o=w.options.get(i);
            if(!o.stack.isEmpty())TacticalUi.item(g,o.stack,x-8,y-10,16);
            else TacticalUi.icon(g,o.icon,x-8,y-11,16,o.enabled?TacticalUi.ACCENT:TacticalUi.GHOST);
            g.drawCenteredString(font,o.label,x,y+8,o.enabled?TacticalUi.INK:TacticalUi.MUTED);
        }
        g.drawCenteredString(font,"×",w.x,w.y-4,TacticalUi.MUTED);
        if(picked>=0&&!w.options.get(picked).enabled){
            String hint=w.source==6&&picked!=1?"Установка пластины — через использование":"Недоступно";
            int tx=Math.max(3,Math.min(WIDTH-font.width(hint)-3,w.x-font.width(hint)/2));
            g.fill(tx-2,w.y+RADIUS+1,tx+font.width(hint)+2,w.y+RADIUS+13,TacticalUi.DARK);
            text(g,hint,tx,w.y+RADIUS+3,TacticalUi.MUTED);
        }
        g.pose().popPose();
    }
    private static void ring(GuiGraphics g,int cx,int cy,int inner,int outer,double start,double end,int color){
        VertexConsumer v=g.bufferSource().getBuffer(RenderType.gui());Matrix4f matrix=g.pose().last().pose();
        int steps=Math.max(2,(int)Math.ceil((end-start)/.10));
        for(int i=0;i<steps;i++){
            double a=start+(end-start)*i/steps,b=start+(end-start)*(i+1)/steps;
            vertex(v,matrix,cx,cy,outer,a,color);vertex(v,matrix,cx,cy,inner,a,color);
            vertex(v,matrix,cx,cy,inner,b,color);vertex(v,matrix,cx,cy,outer,b,color);
        }
    }
    private static void vertex(VertexConsumer v,Matrix4f m,int x,int y,int radius,double a,int color){
        v.addVertex(m,x+(float)Math.cos(a)*radius,y+(float)Math.sin(a)*radius,0).setColor(color);
    }
    private void chooseWheel(){
        Wheel w=wheel;wheel=null;
        int idx=TacticalLayout.sector(mx-w.x,my-w.y,w.options.size(),RADIUS);
        if(idx<0)return;
        Option o=w.options.get(idx);
        if(!o.enabled)return;
        if(!ItemStack.matches(w.original,stack(w.source)))return;
        switch(o.action){
            case "slot" -> {if(active(o.slot))click(o.slot,0,ClickType.PICKUP);}
            case "move" -> {if(active(o.slot))click(o.slot,0,ClickType.QUICK_MOVE);}
            case "drop" -> {if(active(o.slot)&&menu.getCarried().isEmpty())click(o.slot,0,ClickType.THROW);}
            case "pack" -> action("pack");
            case "front","back" -> {onClose();TacticalGear.removePlate(o.action.equals("front"));}
            case "vision" -> {onClose();TacticalGear.toggleVision();}
            case "visor" -> {onClose();TacticalGear.toggleVisor();}
            default -> {}
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        mouse(x,y);
        if(wheel!=null){if(button==0)chooseWheel();else wheel=null;return true;}
        if(button==0){
            int tab=TacticalLayout.tabAt(mx,my);
            if(tab>=0){tab(tab);return true;}
        }
        Area a=hovered();
        if(a==null){
            if((mx<0||my<0||mx>=WIDTH||my>=heightUnits)&&button<2)click(-999,button,ClickType.PICKUP);
            return true;
        }
        if(a.id<0){if(button==0)action(a.action);return true;}
        if(!a.enabled||!active(a.id))return true;
        if(button==2&&special(a.id)){openWheel(a);return true;}
        if(button==1&&special(a.id)&&menu.getCarried().isEmpty()){openWheel(a);return true;}
        if(button==0&&!hasShiftDown()&&menu.getCarried().isEmpty()&&(special(a.id)||!stack(a.id).isEmpty())){
            pending=a;pendingOriginal=stack(a.id).copy();pressX=mx;pressY=my;dragging=false;return true;
        }
        if(button<2)click(a.id,button,hasShiftDown()?ClickType.QUICK_MOVE:ClickType.PICKUP);
        return true;
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(pending==null||button!=0)return false;
        mouse(x,y);
        if(!dragging&&TacticalLayout.moved(mx,my,pressX,pressY)){
            dragging=true;
            if(active(pending.id)&&!pendingOriginal.isEmpty()&&ItemStack.matches(pendingOriginal,stack(pending.id))&&menu.getCarried().isEmpty())
                click(pending.id,0,ClickType.PICKUP);
        }
        return true;
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(button!=0||pending==null)return false;
        mouse(x,y);Area source=pending;pending=null;
        if(dragging){
            Area target=hovered();
            if(target!=null&&target.id>=0&&active(target.id)&&!menu.getCarried().isEmpty())
                click(target.id,0,ClickType.PICKUP);
        }else if(source.inside(mx,my)&&active(source.id)&&ItemStack.matches(pendingOriginal,stack(source.id)))openWheel(source);
        dragging=false;return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(wheel!=null&&key==256){wheel=null;return true;}
        if(minecraft.options.keyInventory.matches(key,scan)){onClose();return true;}
        if(KitClient.enabled()&&FieldMedicineClient.OPEN.matches(key,scan)){action("health");return true;}
        Area a=hovered();
        if(wheel==null&&a!=null&&a.id>=0&&active(a.id)&&menu.getCarried().isEmpty()){
            if(minecraft.options.keyDrop.matches(key,scan)){click(a.id,hasControlDown()?1:0,ClickType.THROW);return true;}
            for(int i=0;i<9;i++)if(minecraft.options.keyHotbarSlots[i].matches(key,scan)){click(a.id,i,ClickType.SWAP);return true;}
        }
        return super.keyPressed(key,scan,mods);
    }
    private record Area(int x,int y,int w,int h,int id,String action,String hint,boolean enabled){
        boolean inside(int x0,int y0){return x0>=x&&x0<x+w&&y0>=y&&y0<y+h;}
    }
    private record Option(String label,String icon,String action,int slot,boolean enabled,ItemStack stack){}
    private record Wheel(int x,int y,int source,ItemStack original,List<Option> options){}
}
