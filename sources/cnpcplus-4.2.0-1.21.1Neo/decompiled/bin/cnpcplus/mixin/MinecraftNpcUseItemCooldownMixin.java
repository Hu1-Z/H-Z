package bin.cnpcplus.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Minecraft.class, remap = false)
public class MinecraftNpcUseItemCooldownMixin {
   @Shadow
   private int rightClickDelay;
   @Shadow
   public LocalPlayer player;
   @Shadow
   public HitResult hitResult;

   @Redirect(method = "startUseItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;rightClickDelay:I", opcode = 181), require = 1)
   private void cnpcplus$keepUsableItemResponsive(Minecraft minecraft, int delay) {
      ItemStack held = this.player == null ? ItemStack.EMPTY : this.player.getMainHandItem();
      boolean usingItemOnNpc = this.hitResult instanceof EntityHitResult hit
         && hit.getEntity() instanceof EntityNPCInterface
         && !held.isEmpty()
         && held.getUseAnimation() != UseAnim.NONE;
      this.rightClickDelay = usingItemOnNpc ? 0 : delay;
   }
}
