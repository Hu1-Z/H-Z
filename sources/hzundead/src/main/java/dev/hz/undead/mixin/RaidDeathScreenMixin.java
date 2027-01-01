package dev.hz.undead.mixin;
import dev.hz.undead.RaidRespawn;
import dev.hz.undead.RaidRespawnClient;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
abstract class RaidDeathScreenMixin extends Screen {
    protected RaidDeathScreenMixin(Component title){super(title);}
    @Unique private Button hzundead$vanilla,hzundead$home,hzundead$raid,hzundead$world,hzundead$quit;
    @Unique private int hzundead$quitY;
    @Inject(method="init",at=@At("TAIL"))
    private void hzundead$init(CallbackInfo ci){
        hzundead$vanilla=null;hzundead$quit=null;
        for(var listener:children())if(listener instanceof Button b){
            if(hzundead$vanilla==null)hzundead$vanilla=b;else if(hzundead$quit==null)hzundead$quit=b;
        }
        if(hzundead$vanilla==null)return;
        hzundead$quitY=hzundead$quit==null?0:hzundead$quit.getY();
        int x=hzundead$vanilla.getX(),y=hzundead$vanilla.getY(),w=hzundead$vanilla.getWidth();
        hzundead$home=addRenderableWidget(Button.builder(Component.literal("Домашний спальник"),b->RaidRespawn.chooseHome()).bounds(x,y+24,w,20).build());
        hzundead$raid=addRenderableWidget(Button.builder(Component.literal("Рейдерский спальник"),b->RaidRespawn.chooseRaider()).bounds(x,y+48,w,20).build());
        hzundead$world=addRenderableWidget(Button.builder(Component.literal("Появиться"),b->RaidRespawn.chooseWorld()).bounds(x,y,w,20).build());
        hzundead$refresh();
    }
    @Inject(method="tick",at=@At("TAIL"))
    private void hzundead$tick(CallbackInfo ci){hzundead$refresh();}
    @Unique private void hzundead$refresh(){
        if(hzundead$vanilla==null||hzundead$home==null)return;
        boolean active=RaidRespawnClient.restricted();
        hzundead$vanilla.visible=false;hzundead$vanilla.active=false;
        hzundead$world.visible=true;hzundead$world.active=true;
        int home=RaidRespawnClient.home(),raid=RaidRespawnClient.raider();
        boolean showHome=active&&home>=0,showRaid=active&&raid>=0;
        hzundead$home.visible=showHome;hzundead$raid.visible=showRaid;
        // Only actual eligible options occupy a row. A raider can respawn without a home bag.
        int y=hzundead$world.getY();
        hzundead$home.setY(y+24);hzundead$raid.setY(y+(showHome?48:24));
        if(hzundead$quit!=null)hzundead$quit.setY(hzundead$quitY+(showHome?24:0)+(showRaid?24:0));
        hzundead$home.active=home==0;hzundead$raid.active=raid==0;hzundead$world.active=true;
        hzundead$home.setMessage(Component.literal("Спальник на базе"+(home>0?" ("+(home+19)/20+" с)":"")));
        hzundead$raid.setMessage(Component.literal("Рейдерский"+(raid<0?" — недоступен":" ("+RaidRespawnClient.uses()+"/2"+(raid>0?", "+(raid+19)/20+" с":"")+")")));
    }
}
