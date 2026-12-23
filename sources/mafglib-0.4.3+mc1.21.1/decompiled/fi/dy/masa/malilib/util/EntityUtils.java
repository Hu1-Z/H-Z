package fi.dy.masa.malilib.util;

import com.mojang.datafixers.util.Either;
import fi.dy.masa.malilib.util.nbt.NbtEntityUtils;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EntityUtils extends NbtEntityUtils {
   @Nullable
   public static Entity getCameraEntity() {
      Minecraft mc = Minecraft.getInstance();
      Entity entity = mc.getCameraEntity();
      if (entity == null) {
         entity = mc.player;
      }

      return entity;
   }

   public static boolean hasTurtleHelmetEquipped(Player player) {
      if (player == null) {
         return false;
      }

      ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
      return !stack.isEmpty() && stack.is(Items.TURTLE_HELMET);
   }

   public record FakeLeashData(int unresolvedLeashHolderId, @Nullable Entity leashHolder, @Nullable Either<UUID, BlockPos> unresolvedLeashData) {
   }
}
