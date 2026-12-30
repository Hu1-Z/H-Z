package dev.hz.undead;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class RaidRespawnClient{
    private static boolean restricted;
    private static int home=-1,raider=-1,uses;
    private static Object world;
    static {RaidRespawn.client=p->{world=Minecraft.getInstance().level;restricted=p.restricted();home=p.homeTicks();raider=p.raiderTicks();uses=p.raiderUses();};}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var level=Minecraft.getInstance().level;
        if(level!=world){restricted=false;home=raider=-1;uses=0;world=level;}
        if(home>0)home--;if(raider>0)raider--;
    }
    public static boolean restricted(){return restricted;}
    public static int home(){return home;}
    public static int raider(){return raider;}
    public static int uses(){return uses;}
}
