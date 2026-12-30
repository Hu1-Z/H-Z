package dev.hz.undead;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

final class RegionScreen extends Screen {
    private static final int PANEL=336,HEIGHT=226,WHITE=0xFFE5E9ED,MUTED=0xFFA8B5C2,ACCENT=0xFF73DABE;
    private CompoundTag state;
    private List<CompoundTag> regions=List.of();
    private boolean selectCurrent;
    private int tab, page,createPreset=Preset.CITY.ordinal(),draftPreset,scroll;
    private String selected="",filter="",newId="",density="",population="",confirm="";
    private EditBox search,name,densityBox;
    private Button presetButton,densityButton,deleteButton;
    private int x,y,rows;

    private RegionScreen(CompoundTag snapshot){super(tr("title"));update(snapshot);}
    static void receive(CompoundTag snapshot){
        Minecraft mc=Minecraft.getInstance();
        if(snapshot.getBoolean("open"))mc.setScreen(new RegionScreen(snapshot));
        else if(mc.screen instanceof RegionScreen screen && screen.state.getString("dimension").equals(snapshot.getString("dimension"))){
            screen.update(snapshot);screen.build();
        }
    }
    private static Component tr(String key,Object... values){return Component.translatable("gui.hzundead.region."+key,values);}
    private void update(CompoundTag snapshot){
        String status=snapshot.getString("status");
        if(status.equals("created")&&snapshot.getBoolean("success")){selected=newId;tab=0;filter="";page=0;newId="";}
        if(status.equals("deleted")&&snapshot.getBoolean("success"))selected="";
        if(snapshot.contains("population")){population=snapshot.getString("population");scroll=0;}
        state=snapshot;
        ListTag list=snapshot.getList("regions",Tag.TAG_COMPOUND);var values=new ArrayList<CompoundTag>();
        for(int i=0;i<list.size();i++)values.add(list.getCompound(i));
        regions=List.copyOf(values);
        if(selectCurrent){
            selected=state.getString("current");filter="";page=0;selectCurrent=false;
            for(int i=0;i<regions.size();i++)if(regions.get(i).getString("id").equals(selected))page=i/5;
        }else if(find(selected)==null)selected=state.getString("current");
        syncDraft();confirm="";
    }
    private CompoundTag find(String id){for(var r:regions)if(r.getString("id").equals(id))return r;return null;}
    private void syncDraft(){var r=find(selected);draftPreset=r==null?Preset.CITY.ordinal():r.getInt("preset");density=r==null?"":Integer.toString(r.getInt("density"));}
    private void send(RegionNetwork.Action action,String id,int value){
        PacketDistributor.sendToServer(new RegionNetwork.Request(state.getString("dimension"),action.ordinal(),id,value));
    }
    private void send(RegionNetwork.Action action){send(action,"",0);}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        x=(width-PANEL)/2;y=(height-HEIGHT)/2;rows=5;
        int tx=x+10,ty=y+26;
        button(tx,ty,102,20,tr("regions"),()->switchTab(0)).active=tab!=0;
        button(tx+104,ty,104,20,tr("create"),()->switchTab(1)).active=tab!=1;
        button(tx+210,ty,104,20,tr("population"),()->switchTab(2)).active=tab!=2;
        button(x+PANEL-26,y+4,20,18,Component.literal("×"),this::onClose);
        if(tab==0)regionWidgets();
        else if(tab==1)createWidgets();
        else populationWidgets();
    }
    private void build(){setFocused(null);clearWidgets();search=null;name=null;densityBox=null;presetButton=null;densityButton=null;deleteButton=null;init();}
    private void switchTab(int n){
        tab=n;confirm="";build();if(n==2)send(RegionNetwork.Action.POPULATION);
    }
    private Button button(int bx,int by,int w,int h,Component message,Runnable click){
        return addRenderableWidget(Button.builder(message,b->click.run()).bounds(bx,by,w,h).build());
    }
    private EditBox entry(int bx,int by,int w,int h,String text,int limit,Component hint){
        EditBox e=new EditBox(font,bx,by,w,h,hint);e.setMaxLength(limit);e.setValue(text);e.setHint(hint);return addRenderableWidget(e);
    }
    private List<CompoundTag> filtered(){
        return regions.stream().filter(r->r.getString("id").toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))).toList();
    }
    private void regionWidgets(){
        search=entry(x+10,y+64,128,19,filter,48,tr("filter"));
        search.setResponder(v->{filter=v;page=0;rebuildSearch();});
        listButtons();
        CompoundTag r=find(selected);
        button(x+146,y+57,180,18,tr("current"),()->{
            selectCurrent=true;send(RegionNetwork.Action.REFRESH);
        });
        if(r==null)return;
        presetButton=button(x+146,y+111,111,20,preset(draftPreset),()->{draftPreset=(draftPreset+1)%Preset.values().length;presetButton.setMessage(preset(draftPreset));});
        button(x+260,y+111,66,20,tr("apply"),()->send(RegionNetwork.Action.PRESET,selected,draftPreset));
        densityBox=entry(x+146,y+144,44,19,density,2,Component.literal("0-32"));
        densityBox.setFilter(v->v.matches("[0-9]{0,2}"));
        densityBox.setResponder(v->{density=v;if(densityButton!=null)densityButton.active=validDensity();});
        densityButton=button(x+193,y+143,64,20,tr("apply"),()->{if(validDensity())send(RegionNetwork.Action.DENSITY,selected,Integer.parseInt(density));});
        densityButton.active=validDensity();
        button(x+260,y+143,66,20,tr(r.getBoolean("siege")?"siege_on":"siege_off"),
                ()->send(RegionNetwork.Action.SIEGE,selected,r.getBoolean("siege")?0:1)).active=r.getInt("preset")!=Preset.SAFE.ordinal();
        deleteButton=button(x+146,y+170,180,20,tr("delete"),()->{
            if(confirm.equals(selected)){send(RegionNetwork.Action.DELETE,selected,0);confirm="";deleteButton.setMessage(tr("delete"));}
            else{confirm=selected;deleteButton.setMessage(tr("confirm_delete"));}
        });
    }
    private boolean validDensity(){try{int n=Integer.parseInt(density);return n>=0&&n<=32;}catch(NumberFormatException e){return false;}}
    private final List<Button> regionRows=new ArrayList<>();
    private Button previous,next;
    private void listButtons(){
        regionRows.clear();
        for(int i=0;i<rows;i++){
            int index=i;
            regionRows.add(button(x+10,y+86+20*i,128,19,Component.empty(),()->choose(index)));
        }
        previous=button(x+10,y+187,24,17,Component.literal("<"),()->{if(page>0)page--;rebuildSearch();});
        next=button(x+114,y+187,24,17,Component.literal(">"),()->{page++;rebuildSearch();});
        rebuildSearch();
    }
    private void choose(int index){
        List<CompoundTag> list=filtered();int i=page*rows+index;
        if(i>=list.size())return;selected=list.get(i).getString("id");syncDraft();confirm="";build();
    }
    private void rebuildSearch(){
        if(regionRows.size()!=rows||previous==null||next==null)return;
        List<CompoundTag> list=filtered();page=Math.max(0,Math.min(page,Math.max(0,(list.size()-1)/rows)));
        for(int i=0;i<rows;i++){
            Button b=regionRows.get(i);int index=page*rows+i;
            b.visible=index<list.size();b.active=b.visible;
            if(b.visible){
                var r=list.get(index);String id=r.getString("id");
                b.setMessage(Component.literal(font.plainSubstrByWidth((id.equals(selected)?"▶ ":"")+id,112)));
                b.setTooltip(Tooltip.create(Component.literal(id)));
            }
        }
        previous.active=page>0;next.active=(page+1)*rows<list.size();
    }
    private void createWidgets(){
        button(x+10,y+83,154,20,tr("pos1_here"),()->send(RegionNetwork.Action.POS1));
        button(x+172,y+83,154,20,tr("pos2_here"),()->send(RegionNetwork.Action.POS2));
        name=entry(x+10,y+130,316,20,newId,48,tr("new_id"));
        name.setFilter(v->v.matches("[a-z0-9_-]{0,48}"));name.setResponder(v->newId=v);
        presetButton=button(x+10,y+157,154,20,preset(createPreset),()->{
            createPreset=(createPreset+1)%Preset.values().length;presetButton.setMessage(preset(createPreset));
        });
        button(x+172,y+157,154,20,tr("create_region"),()->send(RegionNetwork.Action.CREATE,newId,createPreset));
    }
    private void populationWidgets(){
        button(x+10,y+177,130,20,tr("refresh"),()->send(RegionNetwork.Action.POPULATION));
        button(x+254,y+177,34,20,Component.literal("↑"),()->scroll=Math.max(0,scroll-8));
        button(x+292,y+177,34,20,Component.literal("↓"),()->scroll=Math.min(maxScroll(),scroll+8));
    }
    private List<FormattedCharSequence> popLines(){
        List<FormattedCharSequence> lines=new ArrayList<>();
        for(String line:population.split("\\R"))lines.addAll(font.split(Component.literal(line),304));
        return lines;
    }
    private int maxScroll(){return Math.max(0,(popLines().size()-10)*10);}
    private Component preset(int i){return Component.literal(Preset.values()[Math.clamp(i,0,Preset.values().length-1)].name());}
    private String point(String key){return state.contains(key+"X")?state.getInt(key+"X")+", "+state.getInt(key+"Z"):tr("unset").getString();}
    // Screen.render renders the background before its widgets. Draw all panel
    // labels in that same pass, after vanilla's world blur, so a later blur
    // cannot smear the title, coordinates, population text or status.
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){
        super.renderBackground(g,mx,my,dt);
        g.fill(x,y,x+PANEL,y+HEIGHT,0xFF18222B);
        g.fill(x,y,x+PANEL,y+2,ACCENT);
        g.fill(x+8,y+50,x+PANEL-8,y+51,0xFF42515B);
        g.drawString(font,title,x+10,y+9,WHITE,false);
        if(tab==0)renderRegions(g);
        else if(tab==1)renderCreate(g);
        else renderPopulation(g);
        String status=state.getString("status");
        if(!status.isEmpty())g.drawString(font,font.plainSubstrByWidth(tr("status."+status).getString(),PANEL-20),x+10,y+211,state.getBoolean("success")?ACCENT:0xFFFF9B87,false);
        else g.drawString(font,font.plainSubstrByWidth(state.getString("dimension")+" | X "+state.getInt("x")+" Z "+state.getInt("z"),PANEL-20),x+10,y+211,MUTED,false);
    }
    private void renderRegions(GuiGraphics g){
        g.drawString(font,tr("list_count",regions.size()),x+10,y+54,MUTED,false);
        g.drawCenteredString(font,(page+1)+"/"+Math.max(1,(filtered().size()+rows-1)/rows),x+74,y+191,MUTED);
        CompoundTag r=find(selected);
        if(r==null){
            g.drawString(font,tr("no_selection"),x+146,y+86,MUTED,false);
            if(state.getString("current").isEmpty()){
                g.drawString(font,tr("default_forest"),x+146,y+105,WHITE,false);
                g.drawString(font,tr("default_forest_rules"),x+146,y+120,MUTED,false);
            }
            return;
        }
        g.drawString(font,font.plainSubstrByWidth(r.getString("id"),178),x+146,y+79,ACCENT,false);
        g.drawString(font,"X "+r.getInt("minX")+" .. "+r.getInt("maxX"),x+146,y+90,WHITE,false);
        g.drawString(font,"Z "+r.getInt("minZ")+" .. "+r.getInt("maxZ"),x+146,y+100,WHITE,false);
        g.drawString(font,tr("density"),x+146,y+133,MUTED,false);
        g.drawString(font,tr("siege"),x+260,y+133,MUTED,false);
        String cur=state.getString("current");
        g.drawString(font,font.plainSubstrByWidth(tr("here",cur.isEmpty()?"FOREST":cur).getString(),178),x+146,y+195,MUTED,false);
    }
    private void renderCreate(GuiGraphics g){
        g.drawString(font,"POS1: "+point("a"),x+10,y+69,WHITE,false);
        g.drawString(font,"POS2: "+point("b"),x+172,y+69,WHITE,false);
        g.drawString(font,tr("id"),x+10,y+118,MUTED,false);
        g.drawString(font,tr("select_hint"),x+10,y+190,MUTED,false);
    }
    private void renderPopulation(GuiGraphics g){
        g.fill(x+10,y+59,x+326,y+171,0xFF11191F);
        g.enableScissor(x+12,y+62,x+324,y+167);
        int py=y+63-scroll;
        for(var line:popLines()){g.drawString(font,line,x+15,py,WHITE,false);py+=10;}
        g.disableScissor();
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        if(tab==2){scroll=Math.clamp(scroll-(int)(vertical*20),0,maxScroll());return true;}
        if(tab==0 && mx>=x+10&&mx<x+138){page+=vertical>0?-1:1;rebuildSearch();return true;}
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }
}
