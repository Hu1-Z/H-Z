package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.List;
import java.util.WeakHashMap;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EndermanSkullBlockTile extends SkullBlockEntity {
   private static final WeakHashMap<Level, EnderMan> FAKE_ENDERMAN = new WeakHashMap<>();
   private float prevMouthAnim;
   private float mouthAnim;
   private int watchTime;

   public EndermanSkullBlockTile(BlockPos blockPos, BlockState blockState) {
      super(blockPos, blockState);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, EndermanSkullBlockTile tile) {
      if (level.isClientSide) {
         boolean watched = (Boolean)state.getValue(ModBlockProperties.WATCHED);
         tile.prevMouthAnim = tile.mouthAnim;
         tile.mouthAnim = Mth.clamp(tile.mouthAnim + (watched ? 0.5F : -0.5F), 0.0F, 1.0F);
      } else {
         boolean watched = isBeingWatched(level, pos, state);
         if (!watched) {
            tile.watchTime = 0;
         } else {
            tile.watchTime++;
         }

         int wantedPower = Mth.clamp(watched ? 1 + tile.watchTime / CommonConfigs.Redstone.ENDERMAN_HEAD_INCREMENT.get() : 0, 0, 15);
         if ((Boolean)state.getValue(ModBlockProperties.WATCHED) != watched || (Integer)state.getValue(EndermanSkullBlock.POWER) != wantedPower) {
            level.setBlockAndUpdate(
               pos, (BlockState)((BlockState)state.setValue(ModBlockProperties.WATCHED, watched)).setValue(EndermanSkullBlock.POWER, wantedPower)
            );
         }
      }
   }

   public static void clearCache() {
      FAKE_ENDERMAN.clear();
   }

   public static boolean isBeingWatched(Level level, BlockPos pos, BlockState state) {
      int range = 20;
      List<Player> players = level.getEntitiesOfClass(
         Player.class, AABB.encapsulatingFullBlocks(pos.offset(-range, -range, -range), pos.offset(range, range, range))
      );
      EnderMan fakeEnderman = FAKE_ENDERMAN.computeIfAbsent(level, l -> new EnderMan(EntityType.ENDERMAN, l));
      fakeEnderman.setPos(pos.getX() + 0.5, pos.getY() + 0.5 - fakeEnderman.getEyeHeight(), pos.getZ() + 0.5);

      for (Player player : players) {
         fakeEnderman.lookAt(player, 360.0F, 360.0F);
         ItemStack itemstack = player.getItemBySlot(EquipmentSlot.HEAD);
         if (!SuppPlatformStuff.isEndermanMask(fakeEnderman, player, itemstack)) {
            HitResult result = player.pick(64.0, 1.0F, false);
            if (result instanceof BlockHitResult hit && hit.getBlockPos().equals(pos) && isLookingAtFace(pos, state, result.getLocation(), hit.getDirection())) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isLookingAtFace(BlockPos pos, BlockState state, Vec3 location, Direction face) {
      if (CommonConfigs.Redstone.ENDERMAN_HEAD_WORKS_FROM_ANY_SIDE.get()) {
         return true;
      }

      if (face.getAxis() == Axis.Y) {
         return false;
      }

      if (state.hasProperty(WallSkullBlock.FACING)) {
         Direction f = (Direction)state.getValue(WallSkullBlock.FACING);
         return f == face;
      }

      if (state.hasProperty(SkullBlock.ROTATION)) {
         Integer r = (Integer)state.getValue(SkullBlock.ROTATION);
         float angle = r.intValue() * 22.5F;
         if (angle % 90.0F == 0.0F) {
            return Direction.fromYRot(angle).getOpposite() == face;
         }

         location = location.subtract(Vec3.atCenterOf(pos));
         Vec3 relative = location.yRot(angle * (float) (Math.PI / 180.0));
         if (relative.x < -0.25 || relative.x > 0.25) {
            return false;
         }

         if (relative.z > 0.0) {
            return false;
         }
      }

      return true;
   }

   public BlockEntityType<?> getType() {
      return ModRegistry.ENDERMAN_SKULL_TILE.get();
   }

   public boolean isValidBlockState(BlockState blockState) {
      return PlatHelper.getPlatform().isFabric() ? this.getType().isValid(blockState) : super.isValidBlockState(blockState);
   }

   public float getMouthAnimation(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevMouthAnim, this.mouthAnim);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("WatchTime", this.watchTime);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.watchTime = tag.getInt("WatchTime");
   }

   @Nullable
   public ResourceLocation getNoteBlockSound() {
      return ModSounds.IMITATE_ENDERMAN.getId();
   }
}
