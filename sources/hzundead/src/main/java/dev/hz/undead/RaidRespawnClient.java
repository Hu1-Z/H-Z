package dev.hz.undead;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class RaidRespawnClient{
    private static boolean restricted,hasBed;
    private static int ticks;
    private static Object world;
    static {RaidRespawn.client=p->{world=Minecraft.getInstance().level;restricted=p.restricted();hasBed=p.hasBed();ticks=p.ticks();};}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var level=Minecraft.getInstance().level;
        if(level!=world){restricted=false;ticks=0;world=level;}
        if(ticks>0)ticks--;
    }
    public static boolean restricted(){return restricted;}
    public static boolean hasBed(){return hasBed;}
    public static int seconds(){return Math.max(0,(ticks+19)/20);}
}
