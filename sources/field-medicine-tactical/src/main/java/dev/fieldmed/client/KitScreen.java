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
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;

final class KitScreen extends Screen implements MenuAccess<KitMenu> {
    static final int WIDTH=TacticalLayout.INVENTORY_WIDTH;
    private static final int HEIGHT=TacticalLayout.INVENTORY_HEIGHT;
    private static final int RADIUS=53;
    private static boolean nextCraft;
    private final KitMenu menu;
    private final GunPreview[] previews={new GunPreview(),new GunPreview(),new GunPreview()};
    private final List<Area> areas=new ArrayList<>();
    private boolean reserve,craft,showPockets;
    private int page,mx,my,left,top,heightUnits;
    private float scale;
    private Area pending;
    private ItemStack pendingOriginal=ItemStack.EMPTY;
    private double pressX,pressY;
    private boolean dragging;
    private int distribute=-1,distributionSource=-1;
    private boolean distributing;
    private final java.util.Set<Integer> distributed=new java.util.HashSet<>();
    private Wheel wheel;

    KitScreen(KitMenu menu,Inventory inventory,Component title){
        super(title);this.menu=menu;this.craft=!menu.looting();nextCraft=false;this.showPockets=!menu.looting();
    }
    static void requestCraft(boolean craft){nextCraft=craft;}
    static float screenScale(int w,int h){return TacticalLayout.scaleFor(w,h,WIDTH,HEIGHT);}
    static int screenTop(int h,float s){return TacticalLayout.top(h,HEIGHT,s);}
    @Override public KitMenu getMenu(){return menu;}
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return true;}
    @Override public void onClose(){if(minecraft.player!=null)minecraft.player.closeContainer();}
    @Override public void tick(){
        if(minecraft.player==null||minecraft.player.containerMenu!=menu)minecraft.setScreen(null);
    }
    @Override protected void init(){
        heightUnits=HEIGHT;
        scale=screenScale(width,height);
        left=TacticalLayout.leftFor(width,WIDTH,scale);top=TacticalLayout.top(height,heightUnits,scale);
        wheel=null;pending=null;dragging=false;distribute=-1;distributing=false;distributed.clear();
        TacticalCursor.restore(this);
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
            int itemSize=size<=22?size-2:Math.min(30,size-6);
            TacticalUi.item(g,item,x+(size-itemSize)/2,y+(size-itemSize)/2,itemSize);
        }else if(id>=36&&id<39&&enabled){
            TacticalUi.hotbarGhost(g,id-36,x,y);
        }else if(!ghost.isEmpty()){
            int iconSize=size<=22?12:size-3;
            TacticalUi.icon(g,ghost,x+(size-iconSize)/2,y+(size-iconSize)/2,iconSize,enabled?TacticalUi.GHOST:TacticalUi.DISABLED);
        }else if(!enabled){
            g.fill(x+7,y+8,x+11,y+9,TacticalUi.EDGE);
        }
    }
    private void weapon(GuiGraphics g,int number,int x,int y,int w,int h,String icon){
        int id=35+number;
        add(g,x,y,w,h,id,"",number==3?"Кобура":number==1?"На спине":"На ремне",minecraft.player.getInventory().selected==number-1,true);
        ItemStack item=stack(id);
        if(item.isEmpty()){
            if(number==3){
                int size=Math.min(h-4,w-4);
                TacticalUi.icon(g,icon,x+(w-size)/2,y+(h-size)/2,size,TacticalUi.WEAPON_GHOST);
             }else {
                int iw=Math.min(w-12,94),ih=Math.round(iw*80f/256f);
                TacticalUi.wideIcon(g,icon,x+(w-iw)/2,y+(h-ih)/2,iw,ih,TacticalUi.WEAPON_GHOST);
            }
        }else if(item.getItem() instanceof IGun){
            int pw=Pockets.pistol(item)?Math.min(w-8,34):w-10;
            if(!previews[number-1].draw(g,item,x+(w-pw)/2,y+2,pw,h-4))
                TacticalUi.item(g,item,x+w/2-9,y+3,18);
        }else TacticalUi.item(g,item,x+w/2-8,y+(h-16)/2,16);
    }
    private void gear(GuiGraphics g){
        TacticalUi.panel(g,0,23,TacticalLayout.GEAR_PANEL_WIDTH,TacticalLayout.PANEL_BOTTOM-23);
        int n=TacticalLayout.GEAR;
        cell(g,KitAccessorySlots.DOGTAG,22,30,n,"dogtag","Жетон");
        cell(g,5,78,30,n,"helmet","Голова");
        cell(g,KitAccessorySlots.MASK,135,30,n,"mask","Маска");
        cell(g,KitAccessorySlots.BACKPACK,22,71,n,"backpack","Рюкзак");
        cell(g,KitAccessorySlots.UNIFORM,78,71,n,"jacket","Куртка");
        cell(g,6,135,71,n,"vest","Бронежилет");
        TacticalGear.plateIndicators(g,stack(6),175,81,12,16,2);
        cell(g,KitAccessorySlots.BELT,22,112,n,"belt","Пояс");
        cell(g,7,78,112,n,"pants","Штаны");
        cell(g,KitAccessorySlots.SHOULDERS,135,112,n,"shoulders","Наплечники");
        cell(g,45,22,152,n,"hand","Вторая рука");
        cell(g,8,78,152,n,"boots","Ботинки");
        g.fill(7,193,201,194,TacticalUi.EDGE);
        weapon(g,2,TacticalLayout.RIFLE_X,TacticalLayout.RIFLE_TOP,TacticalLayout.RIFLE_WIDTH,TacticalLayout.RIFLE_HEIGHT,"rifle");
        weapon(g,1,TacticalLayout.RIFLE_X,TacticalLayout.RIFLE_BOTTOM,TacticalLayout.RIFLE_WIDTH,TacticalLayout.RIFLE_HEIGHT,"rifle");
        weapon(g,3,TacticalLayout.PISTOL_X,TacticalLayout.PISTOL_Y,TacticalLayout.PISTOL_SIZE,TacticalLayout.PISTOL_SIZE,"pistol");
    }
    private void pockets(GuiGraphics g){
        TacticalUi.panel(g,TacticalLayout.STORAGE_X,23,WIDTH-TacticalLayout.STORAGE_X,TacticalLayout.PANEL_BOTTOM-23);
        String[] icons={"vest","jacket","pants"};
        String[] hints={"Бронежилет","Куртка","Штаны"};
        for(int group=0;group<3;group++){
            int y=29+group*78;
            TacticalUi.icon(g,icons[group],223,y,12,TacticalUi.MUTED);
            text(g,hints[group],239,y+2,TacticalUi.INK);
            for(int i=0;i<9;i++){
                int id=TacticalLayout.pocketIndex(group,i),x=TacticalLayout.pocketX(i),yy=TacticalLayout.pocketY(group,i);
                if(menu.available(2-group))cell(g,id,x,yy,TacticalLayout.CELL,"","");
                else TacticalUi.cell(g,x,yy,TacticalLayout.CELL,TacticalLayout.CELL,false,false,false);
            }
            if(group<2)g.fill(223,y+67,390,y+68,TacticalUi.EDGE);
        }
        if(menu.looting()||overflow()||!menu.restricted())button(g,WIDTH-25,26,20,16,"storage","","loot");
    }
    /** Real inventory slots beneath the crafting grid, sharing the same menu.
     * No duplicated container or changed capacity. */
    private void craftInventory(GuiGraphics g){
        boolean useReserve=!menu.restricted()||reserve;
        if(menu.restricted()&&overflow())button(g,WIDTH-25,28,20,16,"craftStorage","",reserve?"vest":"backpack");
        if(useReserve){
            TacticalUi.icon(g,"backpack",223,90,12,TacticalUi.MUTED);
            text(g,"Запас",239,92,TacticalUi.INK);
            for(int i=0;i<27;i++)cell(g,154+i,230+i%5*24,108+i/5*24,18,"","");
            return;
        }
        String[] icons={"vest","jacket","pants"};
        String[] hints={"Бронежилет","Куртка","Штаны"};
        for(int group=0;group<3;group++){
            int y=88+group*60;
            TacticalUi.icon(g,icons[group],223,y,12,TacticalUi.MUTED);
            text(g,hints[group],239,y+2,TacticalUi.INK);
            for(int i=0;i<9;i++){
                int id=TacticalLayout.pocketIndex(group,i),x=238+i%5*24,yy=y+15+i/5*21;
                if(menu.available(2-group))cell(g,id,x,yy,18,"","");
                else TacticalUi.cell(g,x,yy,18,18,false,false,false);
            }
            if(group<2)g.fill(223,y+57,390,y+58,TacticalUi.EDGE);
        }
    }
    private boolean overflow(){
        for(int i=154;i<181;i++)if(slot(i).hasItem())return true;
        return false;
    }
    private void side(GuiGraphics g){
        if(!craft&&(showPockets||!menu.looting()&&!reserve&&menu.restricted())){pockets(g);return;}
        TacticalUi.panel(g,TacticalLayout.STORAGE_X,23,WIDTH-TacticalLayout.STORAGE_X,TacticalLayout.PANEL_BOTTOM-23);
        if(craft&&!menu.looting()){
            TacticalUi.icon(g,"craft",218,31,14,TacticalUi.ACCENT);
            for(int i=0;i<4;i++)cell(g,i+1,254+i%2*20,36+i/2*20,18,"","");
            TacticalUi.arrow(g,308,55,TacticalUi.ACCENT);
            cell(g,0,326,46,18,"","");
            g.fill(221,81,390,82,TacticalUi.EDGE);
            craftInventory(g);
            return;
        }
        boolean isLoot=menu.looting()&&!reserve;
        int first=isLoot?46:154,count=isLoot?108:27,per=56,pages=(count+per-1)/per;
        page=Math.max(0,Math.min(page,pages-1));
        TacticalUi.icon(g,isLoot?"loot":"backpack",218,29,12,TacticalUi.MUTED);
        text(g,isLoot?"Трофеи":"Запас",234,31,TacticalUi.MUTED);
        button(g,WIDTH-25,26,20,16,"pockets","","vest");
        for(int i=0;i<per&&page*per+i<count;i++)cell(g,first+page*per+i,219+i%7*24,44+i/7*24,TacticalLayout.LOOT,"","");
        if(pages>1){
            button(g,219,241,24,15,"prev","‹","");
            text(g,(page+1)+"/"+pages,292,245,TacticalUi.MUTED);
            button(g,362,241,24,15,"next","›","");
        }
        if(menu.looting()&&(overflow()||reserve||!menu.restricted()))
            button(g,219,259,70,14,"reserve",reserve?"Трофеи":"Запас","");
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        if(minecraft.player==null)return;
        if(heightUnits!=HEIGHT)init();
        mouse(mouseX,mouseY);areas.clear();
        g.fill(0,0,width,height,TacticalUi.DIM);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(scale,scale,1);
        TacticalUi.tabs(g,0,0,0,mx,my);
        areas.add(new Area(WIDTH-18,1,18,18,-1,"close","",true));
        TacticalUi.close(g,WIDTH-18,1,mx>=WIDTH-18&&mx<WIDTH&&my>=1&&my<19);
        gear(g);side(g);
        int hotY=TacticalLayout.hudY(height,top,scale);
        TacticalUi.panel(g,WIDTH/2-92,hotY-2,184,22);
        for(int i=0;i<9;i++)cell(g,36+i,WIDTH/2-89+i*20,hotY,18,"","");
        if(wheel!=null)drawWheel(g);
        g.pose().popPose();
        TacticalHudPass.renderInventory(g,scale);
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
            case "health" -> {TacticalCursor.remember(this);onClose();minecraft.setScreen(new HealthScreen());}
            case "close" -> onClose();
            case "reserve" -> {reserve=!reserve;showPockets=false;page=0;craft=false;}
            case "craftStorage" -> {reserve=!reserve;page=0;}
            case "storage" -> {showPockets=false;reserve=!menu.looting();page=0;}
            case "pockets" -> {showPockets=true;craft=!menu.looting();page=0;}
            case "prev" -> page=Math.max(0,page-1);
            case "next" -> page++;
            default -> {}
        }
    }
    private void tab(int tab){
        if(tab==0){craft=!menu.looting();reserve=false;showPockets=!menu.looting();page=0;return;}
        TacticalCursor.remember(this);onClose();TacticalUi.navigate(tab,this);
    }
    private void click(int id,int button,ClickType type){
        if(minecraft.player!=null&&minecraft.gameMode!=null&&minecraft.player.containerMenu==menu)
            minecraft.gameMode.handleInventoryMouseClick(menu.containerId,id,button,type,minecraft.player);
    }
    private boolean special(int id){return TacticalLayout.wheelSlot(id);}
    private Option slotOption(int id,String name,String icon){
        return new Option(name,icon,"slot",id,active(id),stack(id));
    }
    private void openWheel(Area a){
        int id=a.id;ItemStack item=stack(id);
        List<Option> options;
        if(id==6){
            ItemStack back=TacticalGear.plate(item,false),front=TacticalGear.plate(item,true);
            options=List.of(new Option("Спина","plate","back",-1,!back.isEmpty(),back),
                new Option("Грудь","plate","front",-1,!front.isEmpty(),front));
        }else if(id==5){
            ItemStack goggles=TacticalGear.goggles(item);
            options=List.of(new Option("Очки","goggles","visor",-1,TacticalGear.visor(item),ItemStack.EMPTY),
                new Option("ПНВ","nvg","vision",-1,!goggles.isEmpty(),goggles));
        }else return;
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
            ring(g,w.x,w.y,10,RADIUS-1,a+.018,b-.018,!o.enabled?TacticalUi.DARK:picked==i?TacticalUi.HOVER:TacticalUi.PANEL);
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
            String hint=w.source==6?"Установка пластины — через использование":"Недоступно";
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
            int tab=TacticalLayout.tabAt(mx,my,0);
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
        if(button<2&&!hasShiftDown()&&!menu.getCarried().isEmpty()&&canDistribute(a)){
            distribute=button;distributionSource=a.id;pressX=mx;pressY=my;distributing=false;distributed.clear();return true;
        }
        if(button==0&&!hasShiftDown()&&menu.getCarried().isEmpty()&&(special(a.id)||!stack(a.id).isEmpty())){
            pending=a;pendingOriginal=stack(a.id).copy();pressX=mx;pressY=my;dragging=false;return true;
        }
        if(button<2)click(a.id,button,hasShiftDown()?ClickType.QUICK_MOVE:ClickType.PICKUP);
        return true;
    }
    private boolean canDistribute(Area a){
        return a!=null&&a.id>0&&a.enabled&&active(a.id)&&menu.canDragTo(slot(a.id))
            &&slot(a.id).mayPlace(menu.getCarried())&&AbstractContainerMenu.canItemQuickReplace(slot(a.id),menu.getCarried(),true);
    }
    private void distributeAt(Area a){
        if(canDistribute(a)&&distributed.add(a.id))click(a.id,1|(distribute<<2),ClickType.QUICK_CRAFT);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(distribute==button){
            mouse(x,y);
            if(!distributing&&TacticalLayout.moved(mx,my,pressX,pressY)){
                distributing=true;
                click(-999,distribute<<2,ClickType.QUICK_CRAFT);
                for(Area a:areas)if(a.id==distributionSource){distributeAt(a);break;}
            }
            if(distributing)distributeAt(hovered());
            return true;
        }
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
        if(distribute==button){
            mouse(x,y);
            if(distributing){distributeAt(hovered());click(-999,2|(distribute<<2),ClickType.QUICK_CRAFT);}
            else{Area a=hovered();if(a!=null&&a.id==distributionSource&&active(a.id))click(a.id,button,ClickType.PICKUP);}
            distribute=-1;distributing=false;distributed.clear();return true;
        }
        if(button!=0||pending==null)return false;
        mouse(x,y);Area source=pending;pending=null;
        if(dragging){
            Area target=hovered();
            if(target!=null&&target.id>=0&&active(target.id)&&!menu.getCarried().isEmpty())
                click(target.id,0,ClickType.PICKUP);
        }else if(source.inside(mx,my)&&active(source.id)&&ItemStack.matches(pendingOriginal,stack(source.id))){
            if(special(source.id))openWheel(source);else click(source.id,0,ClickType.PICKUP);
        }
        dragging=false;return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==256){
            if(distributing)click(-999,2|(distribute<<2),ClickType.QUICK_CRAFT);
            distribute=-1;distributing=false;distributed.clear();
            if(wheel!=null){wheel=null;return true;}
            onClose();return true;
        }
        if(minecraft.options.keyInventory.matches(key,scan))return true;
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
