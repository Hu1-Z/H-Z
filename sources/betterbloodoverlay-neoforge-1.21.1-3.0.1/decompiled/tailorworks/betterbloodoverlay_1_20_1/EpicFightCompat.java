package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.Mesh.DrawingFunction;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.EpicFightRenderTypes;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public class EpicFightCompat {
   private static final Logger LOG = LogUtils.getLogger();

   public static void register(IEventBus modEventBus) {
      try {
         if (registerViaHooks()) {
            LOG.info("[BetterBloodOverlay] Epic Fight compat: event hooks (21.16+ API)");
            return;
         }
      } catch (Throwable t) {
         LOG.warn("[BetterBloodOverlay] Epic Fight hook registration failed, trying legacy event: {}", t.toString());
      }

      try {
         Class.forName("yesman.epicfight.api.client.neoevent.PatchedRenderersEvent$Modify");
         EpicFightLegacyHook.register(modEventBus);
         LOG.info("[BetterBloodOverlay] Epic Fight compat: PatchedRenderersEvent (21.0-21.15 API)");
      } catch (Throwable t) {
         LOG.warn("[BetterBloodOverlay] Epic Fight compat disabled (unknown Epic Fight API): {}", t.toString());
      }
   }

   private static boolean registerViaHooks() throws Exception {
      Class<?> registry;
      try {
         registry = Class.forName("yesman.epicfight.api.client.event.EpicFightClientEventHooks$Registry");
      } catch (ClassNotFoundException e) {
         return false;
      }

      Object hook = registry.getField("MODIFY_PATCHED_ENTITY").get(null);
      Class<?> subType = Class.forName("yesman.epicfight.api.event.subscription.DefaultEventSubscription");
      InvocationHandler h = (proxy, m, args) -> {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value BetterBloodOverlay-EpicFight
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:238)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
         //   at org.jetbrains.java.decompiler.main.ClassWriter.methodLambdaToJava(ClassWriter.java:1017)
         //
         // Bytecode:
         // 00: aload 1
         // 01: invokevirtual java/lang/reflect/Method.getDeclaringClass ()Ljava/lang/Class;
         // 04: ldc java/lang/Object
         // 06: if_acmpne 87
         // 09: aload 1
         // 0a: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
         // 0d: astore 3
         // 0e: bipush -1
         // 0f: istore 4
         // 11: aload 3
         // 12: invokevirtual java/lang/String.hashCode ()I
         // 15: lookupswitch 54 2 -1295482945 42 147696667 27
         // 30: aload 3
         // 31: ldc "hashCode"
         // 33: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
         // 36: ifeq 4b
         // 39: bipush 0
         // 3a: istore 4
         // 3c: goto 4b
         // 3f: aload 3
         // 40: ldc "equals"
         // 42: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
         // 45: ifeq 4b
         // 48: bipush 1
         // 49: istore 4
         // 4b: iload 4
         // 4d: lookupswitch 55 2 0 27 1 37
         // 68: aload 0
         // 69: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
         // 6c: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
         // 6f: goto 86
         // 72: aload 0
         // 73: aload 2
         // 74: bipush 0
         // 75: aaload
         // 76: if_acmpne 7d
         // 79: bipush 1
         // 7a: goto 7e
         // 7d: bipush 0
         // 7e: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
         // 81: goto 86
         // 84: ldc "BetterBloodOverlay-EpicFight"
         // 86: areturn
         // 87: aload 1
         // 88: invokevirtual java/lang/reflect/Method.isDefault ()Z
         // 8b: ifeq 95
         // 8e: aload 0
         // 8f: aload 1
         // 90: aload 2
         // 91: invokestatic java/lang/reflect/InvocationHandler.invokeDefault (Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;
         // 94: areturn
         // 95: ldc "fire"
         // 97: aload 1
         // 98: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
         // 9b: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
         // 9e: ifeq ce
         // a1: aload 2
         // a2: ifnull ce
         // a5: aload 2
         // a6: arraylength
         // a7: bipush 1
         // a8: if_icmpne ce
         // ab: aload 2
         // ac: bipush 0
         // ad: aaload
         // ae: astore 3
         // af: aload 3
         // b0: invokevirtual java/lang/Object.getClass ()Ljava/lang/Class;
         // b3: ldc "get"
         // b5: bipush 1
         // b6: anewarray 40
         // b9: dup
         // ba: bipush 0
         // bb: ldc net/minecraft/world/entity/EntityType
         // bd: aastore
         // be: invokevirtual java/lang/Class.getMethod (Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
         // c1: astore 4
         // c3: aload 4
         // c5: aload 3
         // c6: invokedynamic apply (Ljava/lang/reflect/Method;Ljava/lang/Object;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, tailorworks/betterbloodoverlay_1_20_1/EpicFightCompat.lambda$registerViaHooks$0 (Ljava/lang/reflect/Method;Ljava/lang/Object;Lnet/minecraft/world/entity/EntityType;)Lyesman/epicfight/client/renderer/patched/entity/PatchedEntityRenderer;, (Lnet/minecraft/world/entity/EntityType;)Lyesman/epicfight/client/renderer/patched/entity/PatchedEntityRenderer; ]
         // cb: invokestatic tailorworks/betterbloodoverlay_1_20_1/EpicFightCompat.modify (Ljava/util/function/Function;)V
         // ce: aconst_null
         // cf: areturn
      };
      Object sub = Proxy.newProxyInstance(subType.getClassLoader(), new Class[]{subType}, h);
      hook.getClass().getMethod("registerEvent", subType).invoke(hook, sub);
      return true;
   }

   static void modify(Function<EntityType<?>, PatchedEntityRenderer> lookup) {
      registerLayer(lookup, EntityType.PLAYER, BloodOverlayRenderer.BloodLayer.class);

      for (EntityType<?> type : MobWoundProfiles.supportedTypes()) {
         registerLayer(lookup, type, BloodOverlayRenderer.MobBloodLayer.class);
      }
   }

   private static void registerLayer(Function<EntityType<?>, PatchedEntityRenderer> lookup, EntityType<?> type, Class<?> vanillaLayerClass) {
      PatchedEntityRenderer renderer = lookup.apply(type);
      if (renderer instanceof PatchedLivingEntityRenderer living) {
         living.addPatchedLayer(vanillaLayerClass, new EpicFightCompat.PatchedBloodLayer(living));
         living.addPatchedLayer(ArmorBloodLayer.class, new EpicFightCompat.NoopLayer());
      }
   }

   private static class NoopLayer
      extends PatchedLayer<LivingEntity, LivingEntityPatch<LivingEntity>, EntityModel<LivingEntity>, RenderLayer<LivingEntity, EntityModel<LivingEntity>>> {
      protected void renderLayer(
         LivingEntityPatch<LivingEntity> entitypatch,
         LivingEntity entity,
         RenderLayer<LivingEntity, EntityModel<LivingEntity>> vanillaLayer,
         PoseStack poseStack,
         MultiBufferSource buffers,
         int packedLight,
         OpenMatrix4f[] poses,
         float bob,
         float yRot,
         float xRot,
         float partialTicks
      ) {
      }
   }

   private static class PatchedBloodLayer
      extends PatchedLayer<LivingEntity, LivingEntityPatch<LivingEntity>, EntityModel<LivingEntity>, RenderLayer<LivingEntity, EntityModel<LivingEntity>>> {
      private final PatchedLivingEntityRenderer renderer;

      PatchedBloodLayer(PatchedLivingEntityRenderer renderer) {
         this.renderer = renderer;
      }

      protected void renderLayer(
         LivingEntityPatch<LivingEntity> entitypatch,
         LivingEntity entity,
         RenderLayer<LivingEntity, EntityModel<LivingEntity>> vanillaLayer,
         PoseStack poseStack,
         MultiBufferSource buffers,
         int packedLight,
         OpenMatrix4f[] poses,
         float bob,
         float yRot,
         float xRot,
         float partialTicks
      ) {
         if (WoundStore.hasServerMod()) {
            if (BloodVisuals.epicFightWounds()) {
               if (!BloodOverlayRenderer.tooFarToRender(entity)) {
                  List<WoundStore.ClientWound> wounds = WoundStore.getWounds(entity.getUUID());
                  if (!wounds.isEmpty()) {
                     if (this.renderer.getMeshProvider(entitypatch).get() instanceof SkinnedMesh mesh) {
                        for (WoundStore.ClientWound cw : wounds) {
                           if (cw.texLocation != null) {
                              float alpha = BloodOverlayRenderer.computeAlpha(cw);
                              float r = cw.profile.tintR();
                              float g = cw.profile.tintG();
                              float b = cw.profile.tintB();
                              RenderType renderType = EpicFightRenderTypes.getTriangulated(RenderType.entityTranslucent(cw.texLocation));
                              poseStack.pushPose();
                              poseStack.scale(1.005F, 1.005F, 1.005F);
                              mesh.drawPosed(
                                 poseStack,
                                 buffers.getBuffer(renderType),
                                 DrawingFunction.NEW_ENTITY,
                                 packedLight,
                                 r,
                                 g,
                                 b,
                                 alpha,
                                 OverlayTexture.NO_OVERLAY,
                                 entitypatch.getArmature(),
                                 poses
                              );
                              poseStack.popPose();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
