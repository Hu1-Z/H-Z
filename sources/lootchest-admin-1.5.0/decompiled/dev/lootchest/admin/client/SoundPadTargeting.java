package dev.lootchest.admin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;
import org.joml.Vector3f;

final class SoundPadTargeting {
   private static boolean armed;
   private static String tool = "";

   private SoundPadTargeting() {
   }

   static void setState(String var0, boolean var1) {
      tool = var0;
      armed = var1;
   }

   static void reset() {
      armed = false;
      tool = "";
   }

   static void mouse(Pre var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var0.getAction() == 1 && var1.options.keyUse.matchesMouse(var0.getButton()) && sendDistantTarget(var1)) {
         var0.setCanceled(true);
      }
   }

   static void useItem(InteractionKeyMappingTriggered var0) {
      if (var0.isUseItem() && var0.getHand() == InteractionHand.MAIN_HAND && sendDistantTarget(Minecraft.getInstance())) {
         var0.setSwingHand(false);
         var0.setCanceled(true);
      }
   }

   private static boolean sendDistantTarget(Minecraft var0) {
      if (armed && var0.screen == null && var0.player != null && var0.level != null && var0.mouseHandler.isMouseGrabbed() && !var0.player.isShiftKeyDown()) {
         ItemStack var1 = var0.player.getMainHandItem();
         if (!var1.isEmpty() && BuiltInRegistries.ITEM.getKey(var1.getItem()).toString().equals(tool)) {
            BlockHitResult var2;
            if (var0.hitResult instanceof BlockHitResult var3 && var3.getType() == Type.BLOCK) {
               var2 = var3;
            } else {
               Camera var11 = var0.gameRenderer.getMainCamera();
               if (!var11.isInitialized()) {
                  return false;
               }

               Vec3 var5 = var11.getPosition();
               Vector3f var6 = var11.getLookVector();
               double var7 = (var0.options.getEffectiveRenderDistance() + 1) * 16.0;
               Vec3 var9 = var5.add(var6.x() * var7, var6.y() * var7, var6.z() * var7);
               var2 = var0.level.clip(new ClipContext(var5, var9, Block.OUTLINE, Fluid.NONE, var0.player));
            }

            BlockPos var10 = var2.getBlockPos();
            if (var2.getType() == Type.BLOCK && !var0.player.canInteractWithBlock(var10, 0.0) && var0.level.hasChunkAt(var10)) {
               CompoundTag var12 = new CompoundTag();
               var12.putLong("pos", var10.asLong());
               LootClient.send("sound_target", var12);
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
