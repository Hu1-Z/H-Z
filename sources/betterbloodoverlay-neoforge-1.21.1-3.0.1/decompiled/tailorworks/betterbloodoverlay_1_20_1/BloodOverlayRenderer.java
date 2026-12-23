package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", bus = Bus.MOD, value = Dist.CLIENT)
public class BloodOverlayRenderer {
   private static final int NUM_FRAMES = 4;
   private static final int TICKS_PER_FRAME = 15;
   private static final boolean CORPSE_MOD_LOADED = ModList.get().isLoaded("corpse");
   private static final ResourceLocation[] POISON_TEXTURES = buildPoisonTextures();
   static final Set<EntityType<?>> MESH_TYPES = ConcurrentHashMap.newKeySet();
   static final BloodOverlayRenderer.PartDraw FP_RENDER = (p, ps, vc, l, r, g, b, a) -> p.render(ps, vc, l, OverlayTexture.NO_OVERLAY, argb(r, g, b, a));
   private static final Set<String> OVERLAY_PARTS = Set.of("hat", "jacket", "right_sleeve", "left_sleeve", "right_pants", "left_pants");
   private static final float FADE_IN_TICKS = 5.0F;

   private static ResourceLocation[] buildPoisonTextures() {
      ResourceLocation[] f = new ResourceLocation[4];

      for (int i = 0; i < 4; i++) {
         f[i] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "textures/overlay/blood_poison_" + i + ".png");
      }

      return f;
   }

   @SubscribeEvent
   public static void onAddLayers(AddLayers event) {
      MESH_TYPES.clear();

      for (Model skin : event.getSkins()) {
         PlayerRenderer renderer = (PlayerRenderer)event.getSkin(skin);
         if (renderer != null) {
            renderer.addLayer(new BloodOverlayRenderer.BloodLayer(renderer));
            addArmorBlood(renderer, event.getEntityModels()::bakeLayer, renderer::addLayer);
         }
      }

      for (EntityType<?> type : MobWoundProfiles.supportedTypes()) {
         if (event.getRenderer(type) instanceof LivingEntityRenderer renderer) {
            renderer.addLayer(new BloodOverlayRenderer.MobBloodLayer(renderer));
            if (renderer.getModel() instanceof HumanoidModel) {
               addArmorBlood(renderer, event.getEntityModels()::bakeLayer, renderer::addLayer);
            }
         }
      }

      for (EntityType<?> type : event.getEntityTypes()) {
         if (type != EntityType.PLAYER && !MobWoundProfiles.supports(type) && event.getRenderer(type) instanceof LivingEntityRenderer ler) {
            if (ler.getModel() instanceof HumanoidModel) {
               ler.addLayer(new BloodOverlayRenderer.MobBloodLayer(ler));
               addArmorBlood(ler, event.getEntityModels()::bakeLayer, ler::addLayer);
            } else {
               ler.addLayer(new MeshBloodLayer(ler));
               MESH_TYPES.add(type);
            }
         }
      }

      if (ModList.get().isLoaded("geckolib")) {
         try {
            Map<EntityType<?>, Object> geo = new HashMap<>();

            for (EntityType<?> t : event.getEntityTypes()) {
               Object r = event.getRenderer(t);
               if (r != null) {
                  geo.put(t, r);
               }
            }

            int n = GeckoCompat.addLayers(geo);
            LogUtils.getLogger().info("[BetterBloodOverlay] GeckoLib wounds on {} entity renderers", n);
         } catch (Throwable t) {
            LogUtils.getLogger().warn("[BetterBloodOverlay] GeckoLib compat disabled: {}", t.toString());
         }
      }

      if (ModList.get().isLoaded("azurelib")) {
         try {
            Map<EntityType<?>, Object> az = new HashMap<>();

            for (EntityType<?> t : event.getEntityTypes()) {
               Object r = event.getRenderer(t);
               if (r != null) {
                  az.put(t, r);
               }
            }

            LogUtils.getLogger().info("[BetterBloodOverlay] AzureLib wounds on {} entity renderers", AzureCompat.addLayers(az));
         } catch (Throwable t) {
            LogUtils.getLogger().warn("[BetterBloodOverlay] AzureLib compat disabled: {}", t.toString());
         }
      }
   }

   static void addArmorBlood(LivingEntityRenderer renderer, Function<ModelLayerLocation, ModelPart> bake, Consumer<RenderLayer> add) {
      try {
         add.accept(
            new ArmorBloodLayer(
               renderer, new HumanoidModel(bake.apply(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel(bake.apply(ModelLayers.PLAYER_OUTER_ARMOR))
            )
         );
      } catch (Exception e) {
         LogUtils.getLogger().warn("[BetterBloodOverlay] armour blood layer skipped: {}", e.toString());
      }
   }

   static void renderFirstPersonArm(PoseStack ps, MultiBufferSource buffer, int light, AbstractClientPlayer player, ModelPart arm, ModelPart sleeve) {
      if (WoundStore.hasServerMod()) {
         List<WoundStore.ClientWound> wounds = WoundStore.getWounds(player.getUUID());
         if (!wounds.isEmpty()) {
            long now = player.level().getGameTime();
            boolean overlayOn = BloodVisuals.overlayBlood();

            for (WoundStore.ClientWound cw : wounds) {
               if (cw.texLocation != null) {
                  Limb l = cw.data.limb();
                  if (l == Limb.RIGHT_ARM || l == Limb.LEFT_ARM || cw.smear) {
                     float alpha = computeAlpha(cw, now) * fadeIn(cw, now);
                     if (!(alpha <= 0.01F)) {
                        float r = cw.profile.tintR();
                        float g = cw.profile.tintG();
                        float b = cw.profile.tintB();
                        VertexConsumer vc = buffer.getBuffer(BloodRenderType.woundOverlay(cw.texLocation));
                        FP_RENDER.draw(arm, ps, vc, light, r, g, b, alpha);
                        if (overlayOn && sleeve != null && sleeve.visible) {
                           FP_RENDER.draw(sleeve, ps, vc, light, r, g, b, alpha);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static boolean hasFirstPersonBlood(AbstractClientPlayer player) {
      if (!WoundStore.hasServerMod()) {
         return false;
      }

      for (WoundStore.ClientWound cw : WoundStore.getWounds(player.getUUID())) {
         if (cw.texLocation != null && (cw.smear || cw.data.limb() == Limb.RIGHT_ARM || cw.data.limb() == Limb.LEFT_ARM)) {
            return true;
         }
      }

      return false;
   }

   static void renderWounds(
      List<WoundStore.ClientWound> wounds,
      EntityModel<?> model,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      int overlay,
      long now,
      boolean young
   ) {
      boolean overlayOn = BloodVisuals.overlayBlood();
      Iterator var10 = wounds.iterator();

      while (true) {
         WoundStore.ClientWound cw;
         List<MobWoundProfiles.WoundSite> sites;
         while (true) {
            if (!var10.hasNext()) {
               return;
            }

            cw = (WoundStore.ClientWound)var10.next();
            if (cw.texLocation != null) {
               sites = cw.profile.sites().get(cw.data.limb());
               if (sites != null) {
                  float limbChance = BloodVisuals.limbChance(cw.data.limb());
                  if (!(limbChance <= 0.0F)) {
                     if (!(limbChance < 1.0F)) {
                        break;
                     }

                     int h = cw.data.seed() * -1640531535;
                     float roll = (h >>> 8 & 16777215) / 1.6777216E7F;
                     if (!(roll >= limbChance)) {
                        break;
                     }
                  }
               }
            }
         }

         VertexConsumer vc = buffer.getBuffer(BloodRenderType.woundOverlay(cw.texLocation));
         float alpha = computeAlpha(cw, now) * fadeIn(cw, now);
         if (!(alpha <= 0.01F)) {
            float r = cw.profile.tintR();
            float g = cw.profile.tintG();
            float b = cw.profile.tintB();
            if (young) {
               model.renderToBuffer(poseStack, vc, packedLight, overlay, argb(r, g, b, alpha));
            } else {
               for (MobWoundProfiles.WoundSite site : sites) {
                  if (overlayOn || !OVERLAY_PARTS.contains(site.part())) {
                     ModelPart part = resolvePart(model, site.part());
                     if (part != null) {
                        part.render(poseStack, vc, packedLight, overlay, argb(r, g, b, alpha));
                     }
                  }
               }
            }
         }
      }
   }

   private static float fadeIn(WoundStore.ClientWound cw, long now) {
      long age = now - cw.createdAt;
      return !((float)age >= 5.0F) && age >= 0L ? Math.max(0.0F, (float)age / 5.0F) : 1.0F;
   }

   private static ModelPart resolvePart(EntityModel<?> model, String name) {
      if (model instanceof PlayerModel<?> pm) {
         ModelPart overlay = switch (name) {
            case "hat" -> pm.hat;
            case "jacket" -> pm.jacket;
            case "right_sleeve" -> pm.rightSleeve;
            case "left_sleeve" -> pm.leftSleeve;
            case "right_pants" -> pm.rightPants;
            case "left_pants" -> pm.leftPants;
            default -> null;
         };
         if (overlay != null) {
            return overlay;
         }
      }

      if (model instanceof HumanoidModel<?> hm) {
         return switch (name) {
            case "head" -> hm.head;
            case "body" -> hm.body;
            case "right_arm" -> hm.rightArm;
            case "left_arm" -> hm.leftArm;
            case "right_leg" -> hm.rightLeg;
            case "left_leg" -> hm.leftLeg;
            default -> null;
         };
      } else if (model instanceof HierarchicalModel<?> hier) {
         try {
            return hier.root().getChild(name);
         } catch (Exception e) {
            return null;
         }
      } else {
         return null;
      }
   }

   static float computeAlpha(WoundStore.ClientWound cw) {
      if (cw.isDry) {
         return 0.35F;
      }

      return switch (cw.data.category()) {
         case BLOOD -> 0.5F + cw.data.severity() * 0.5F;
         case BURN -> 0.88F;
         case BRUISE -> 0.7F;
         case BULLET -> 0.92F;
      };
   }

   static float computeAlpha(WoundStore.ClientWound cw, long now) {
      if (cw.scarAt >= 0L) {
         float t = (float)(now - cw.scarAt) / (float)WoundStore.scarFadeTicks();
         return 0.35F * Math.max(0.0F, 1.0F - t);
      } else if (cw.smear) {
         float t = (float)(now - cw.createdAt) / (float)WoundStore.smearLifeTicks();
         return 0.62F * Math.max(0.0F, 1.0F - t);
      } else {
         return computeAlpha(cw);
      }
   }

   private static int poisonFrame(UUID uuid, long now) {
      long start = WoundStore.getPoisonStart(uuid);
      return start == -1L ? 3 : (int)Math.min(3L, Math.max(0L, now - start) / 15L);
   }

   static boolean tooFarToRender(Entity e) {
      Minecraft mc = Minecraft.getInstance();
      Entity cam = mc.getCameraEntity();
      if (cam == null) {
         return false;
      }

      int d = BloodVisuals.renderDistance();
      return e.distanceToSqr(cam) > (double)d * d;
   }

   static int argb(float r, float g, float b, float a) {
      return ARGB32.color(Math.round(a * 255.0F), Math.round(r * 255.0F), Math.round(g * 255.0F), Math.round(b * 255.0F));
   }

   public static class BloodLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
      public BloodLayer(PlayerRenderer renderer) {
         super(renderer);
      }

      public void render(
         @Nonnull PoseStack poseStack,
         @Nonnull MultiBufferSource buffer,
         int packedLight,
         @Nonnull AbstractClientPlayer player,
         float limbSwing,
         float limbSwingAmount,
         float partialTicks,
         float ageInTicks,
         float netHeadYaw,
         float headPitch
      ) {
         if (WoundStore.hasServerMod()) {
            if (!BloodOverlayRenderer.tooFarToRender(player)) {
               UUID uuid = player.getUUID();
               boolean isCorpse = BloodOverlayRenderer.CORPSE_MOD_LOADED && CorpseCompat.isDummyPlayer(player);
               Minecraft mc = Minecraft.getInstance();
               long now = mc.level != null ? mc.level.getGameTime() : 0L;
               int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
               PlayerModel<AbstractClientPlayer> model = (PlayerModel<AbstractClientPlayer>)this.getParentModel();
               List<WoundStore.ClientWound> playerWounds = isCorpse ? WoundStore.getCorpseWounds(uuid) : WoundStore.getWounds(uuid);
               float poison = isCorpse ? 0.0F : WoundStore.getPoisonAmount(uuid);
               if (!playerWounds.isEmpty() || !(poison <= 0.01F)) {
                  BloodOverlayRenderer.renderWounds(playerWounds, model, poseStack, buffer, packedLight, overlay, now, player.isBaby());
                  if (poison > 0.01F) {
                     VertexConsumer vc = buffer.getBuffer(
                        BloodRenderType.woundOverlay(BloodOverlayRenderer.POISON_TEXTURES[BloodOverlayRenderer.poisonFrame(uuid, now)])
                     );
                     model.head.render(poseStack, vc, packedLight, overlay, BloodOverlayRenderer.argb(0.2F, 1.0F, 0.2F, 0.5F + poison * 0.5F));
                  }
               }
            }
         }
      }
   }

   public static class MobBloodLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
      public MobBloodLayer(RenderLayerParent<T, M> parent) {
         super(parent);
      }

      public void render(
         @Nonnull PoseStack poseStack,
         @Nonnull MultiBufferSource buffer,
         int packedLight,
         @Nonnull T entity,
         float limbSwing,
         float limbSwingAmount,
         float partialTicks,
         float ageInTicks,
         float netHeadYaw,
         float headPitch
      ) {
         if (WoundStore.hasServerMod()) {
            if (!BloodOverlayRenderer.tooFarToRender(entity)) {
               List<WoundStore.ClientWound> wounds = WoundStore.getWounds(entity.getUUID());
               if (!wounds.isEmpty()) {
                  Minecraft mc = Minecraft.getInstance();
                  long now = mc.level != null ? mc.level.getGameTime() : 0L;
                  int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
                  BloodOverlayRenderer.renderWounds(wounds, this.getParentModel(), poseStack, buffer, packedLight, overlay, now, entity.isBaby());
               }
            }
         }
      }
   }

   interface PartDraw {
      void draw(ModelPart var1, PoseStack var2, VertexConsumer var3, int var4, float var5, float var6, float var7, float var8);
   }
}
