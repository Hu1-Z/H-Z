package dev.hz.undead;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid="hzundead", bus=EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class StalkerClient {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(StalkerTypes.STALKER.get(), context -> new GeoEntityRenderer<NightStalker>(context, new Model()) {
            @Override protected float getDeathMaxRotation(NightStalker entity) { return 0; }
        });
    }
    private static final class Model extends GeoModel<NightStalker> {
        private static final ResourceLocation GEO = id("geo/night_stalker.geo.json");
        private static final ResourceLocation SKIN = id("textures/entity/night_stalker.png");
        private static final ResourceLocation ANIMATION = id("animations/night_stalker.animation.json");
        private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("hzundead", path); }
        @Override public ResourceLocation getModelResource(NightStalker entity) { return GEO; }
        @Override public ResourceLocation getTextureResource(NightStalker entity) { return SKIN; }
        @Override public ResourceLocation getAnimationResource(NightStalker entity) { return ANIMATION; }
    }
}
