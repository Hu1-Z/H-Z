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
    @Unique private Button hzundead$bed,hzundead$world,hzundead$quit;
    @Unique private int hzundead$quitY;
    @Inject(method="init",at=@At("TAIL"))
    private void hzundead$init(CallbackInfo ci){
        hzundead$bed=null;hzundead$quit=null;
        for(var listener:children())if(listener instanceof Button b){
            if(hzundead$bed==null)hzundead$bed=b;else if(hzundead$quit==null)hzundead$quit=b;
        }
        if(hzundead$bed==null)return;
        hzundead$quitY=hzundead$quit==null?0:hzundead$quit.getY();
        hzundead$world=addRenderableWidget(Button.builder(Component.literal("Возродиться в мире"),b->RaidRespawn.chooseWorld())
            .bounds(hzundead$bed.getX(),hzundead$bed.getY()+24,hzundead$bed.getWidth(),20).build());
        hzundead$world.visible=false;
        hzundead$refresh();
    }
    @Inject(method="tick",at=@At("TAIL"))
    private void hzundead$tick(CallbackInfo ci){hzundead$refresh();}
    @Unique private void hzundead$refresh(){
        if(hzundead$bed==null||hzundead$world==null)return;
        boolean active=RaidRespawnClient.restricted();
        hzundead$world.visible=active;
        if(hzundead$quit!=null)hzundead$quit.setY(hzundead$quitY+(active?24:0));
        if(active){
            int remaining=RaidRespawnClient.seconds();
            hzundead$bed.active=RaidRespawnClient.hasBed()&&remaining==0;
            hzundead$bed.setMessage(Component.literal(RaidRespawnClient.hasBed()?"Кровать"+(remaining>0?" ("+remaining+" с)":""):"Кровать недоступна"));
            hzundead$world.active=true;
        }
    }
}
