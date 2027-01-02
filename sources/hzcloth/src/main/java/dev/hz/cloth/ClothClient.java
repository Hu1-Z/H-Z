package dev.hz.cloth;

import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.api.PackEngineArmorApi;
import com.raiiiden.fracturepoint.gear.GearMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid=HZCloth.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ClothClient {
    private ClothClient() {}
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(()->{
            PackEngineArmorClientApi.addRenderHook(new R15Renderer());
            // PackEngine's default coverage scan only sees Bedrock cubes. R15
            // supplies exact triangles through a render hook, so its shared
            // skeleton has no cubes. Honor our explicit region declarations.
            PackEngineArmorClientApi.addSkinLayerRule((player,hidden)->{
                // Includes armor slots AND equipped Curios; never inventory/hands.
                for(var stack:GearMenus.worn(player)) {
                    var definition=PackEngineArmorApi.definitionOf(stack);
                    if(definition!=null && HZCloth.ID.equals(definition.namespace())) {
                        hidden.addAll(definition.hideSkinLayer());
                    }
                }
            });
        });
    }
}
