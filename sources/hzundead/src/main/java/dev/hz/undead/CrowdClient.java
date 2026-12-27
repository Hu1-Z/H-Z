package dev.hz.undead;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="hzundead",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class CrowdClient {
    private static final KeyMapping STRUGGLE=new KeyMapping("key.hzundead.struggle",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_G,"key.categories.hzundead");
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
        CrowdNetwork.clientPose=CrowdVisual::link;
        e.register(STRUGGLE);NeoForge.EVENT_BUS.addListener(CrowdClient::tick);
    }
    private static void tick(ClientTickEvent.Post e){
        var client=Minecraft.getInstance();
        boolean pressed=false;
        while(STRUGGLE.consumeClick())pressed=true;
        if(pressed&&client.player!=null&&client.screen==null)
            PacketDistributor.sendToServer(new CrowdNetwork.Struggle());
    }
}
