package dev.hz.undead;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid="hzundead", bus=EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class StalkerClient {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(StalkerTypes.CROWN.get(),net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(StalkerTypes.SECOND.get(),net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(StalkerTypes.ACID.get(), AcidPatchRenderer::new);
        event.registerEntityRenderer(StalkerTypes.STALKER.get(), context -> new GeoEntityRenderer<NightStalker>(context, new Model()) {
            @Override public void renderCubesOfBone(PoseStack stack,GeoBone bone,VertexConsumer buffer,
                                                    int light,int overlay,int colour) {
                if (bone.isHidden() || buffer==null) return;
                var vertices=StalkerMesh.PARTS.get(bone.getName());
                if (vertices==null) return;
                var pose=stack.last();
                for(var v:vertices) {
                    buffer.addVertex(pose,v.x(),v.y(),v.z()).setColor(colour)
                            .setUv(v.u(),v.v()).setOverlay(overlay).setLight(light)
                            .setNormal(pose,v.nx(),v.ny(),v.nz());
                }
            }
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
