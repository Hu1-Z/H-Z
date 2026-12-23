package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.block.MimicBlockTile;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.client.screens.SignPostScreen;
import net.mehvahdjukaar.supplementaries.common.block.ITextHolderProvider;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.TextHolder;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StickBlock;
import net.mehvahdjukaar.supplementaries.common.items.SignPostItem;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FramedBlocksCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SignPostBlockTile extends MimicBlockTile implements ITextHolderProvider, IScreenProvider {
   public static final ModelDataKey<Boolean> FRAMED_KEY = ModBlockProperties.FRAMED;
   public static final ModelDataKey<Float> RENDER_OFFSET_KEY = ModBlockProperties.RENDER_OFFSET;
   public static final ModelDataKey<SignPostBlockTile.Sign> SIGN_UP_KEY = ModBlockProperties.SIGN_UP;
   public static final ModelDataKey<SignPostBlockTile.Sign> SIGN_DOWN_KEY = ModBlockProperties.SIGN_DOWN;
   private final SignPostBlockTile.Sign signUp = new SignPostBlockTile.Sign(false, true, 0.0F, VanillaWoodTypes.OAK);
   private final SignPostBlockTile.Sign signDown = new SignPostBlockTile.Sign(false, false, 0.0F, VanillaWoodTypes.OAK);
   private boolean isWaxed = false;
   private float zRenderOffset = 0.0F;
   private boolean framed = false;
   @Nullable
   private UUID playerWhoMayEdit;

   public SignPostBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.WAY_SIGN_TILE.get(), pos, state);
   }

   private static BlockPos getCompassTrackedPos(ServerLevel level, ItemStack itemstack) {
      LodestoneTracker tracker = (LodestoneTracker)itemstack.get(DataComponents.LODESTONE_TRACKER);
      if (tracker != null && tracker.target().isPresent()) {
         GlobalPos gp = (GlobalPos)tracker.target().get();
         if (level.dimension() == gp.dimension()) {
            return ((GlobalPos)tracker.target().get()).pos();
         }
      }

      return level.dimensionType().natural() ? level.getLevelData().getSpawnPos() : null;
   }

   public void addExtraModelData(Builder builder) {
      super.addExtraModelData(builder);
      builder.with(FRAMED_KEY, this.framed).with(SIGN_UP_KEY, this.signUp).with(SIGN_DOWN_KEY, this.signDown).with(RENDER_OFFSET_KEY, this.zRenderOffset);
   }

   @Override
   public TextHolder getTextHolder(int i) {
      return this.getSign(i == 0).text;
   }

   @Override
   public TextHolder getTextHolderAt(Vec3 hit) {
      return this.getClickedSign(hit).text;
   }

   @Override
   public int textHoldersCount() {
      return 2;
   }

   public float getPointingYaw(boolean up) {
      return up ? this.signUp.getPointing() : this.signDown.getPointing();
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.framed = tag.getBoolean("Framed");
      this.signUp.load(tag.getCompound("SignUp"), registries, this.worldPosition);
      this.signDown.load(tag.getCompound("SignDown"), registries, this.worldPosition);
      if (tag.contains("Waxed")) {
         this.isWaxed = tag.getBoolean("Waxed");
      }

      if (this.level != null && this.level.isClientSide) {
         this.requestModelReload();
      }
   }

   private float getStructureYaw() {
      return ((Rotation)this.getBlockState().getValue(CannonBlock.ROTATE_TILE)).ordinal() * 90;
   }

   public boolean setHeldBlock(BlockState state, int index) {
      Block b = state.getBlock();
      if (b instanceof StickBlock) {
         this.zRenderOffset = 0.5625F;
      } else if (b == Blocks.AIR) {
         this.zRenderOffset = 0.0F;
      } else {
         this.zRenderOffset = 0.625F;
      }

      return super.setHeldBlock(state, index);
   }

   public void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.mimic.isAir()) {
         tag.remove("Mimic");
      }

      tag.putBoolean("Framed", this.framed);
      tag.put("SignUp", this.signUp.save(registries));
      tag.put("SignDown", this.signDown.save(registries));
      if (this.isWaxed) {
         tag.putBoolean("Waxed", this.isWaxed);
      }
   }

   public boolean rotateSign(boolean up, float angle, boolean constrainAngle) {
      if (up && this.signUp.active) {
         this.signUp.rotateBy(angle, constrainAngle);
         return true;
      } else if (this.signDown.active) {
         this.signDown.rotateBy(angle, constrainAngle);
         return true;
      } else {
         return false;
      }
   }

   public void openScreen(Level level, Player player, Direction direction, Vec3 hit) {
      SignPostScreen.open(this, this.getClickedSignIndex(hit) ? 0 : 1);
   }

   public float getOffset() {
      return this.zRenderOffset;
   }

   public SignPostBlockTile.Sign getSignUp() {
      return this.signUp;
   }

   public SignPostBlockTile.Sign getSignDown() {
      return this.signDown;
   }

   public SignPostBlockTile.Sign getSign(boolean up) {
      return up ? this.getSignUp() : this.getSignDown();
   }

   public boolean isFramed() {
      return this.framed;
   }

   public boolean trySetSign(WoodType woodType, int r, boolean up, boolean framed) {
      SignPostBlockTile.Sign sign = this.getSign(up);
      if (!sign.active) {
         sign.active = true;
         sign.woodType = woodType;
         if (this.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)) {
            sign.setYaw(90.0F - ((Direction)this.getBlockState().getValue(HorizontalDirectionalBlock.FACING)).toYRot());
         } else {
            sign.setYaw(90.0F + r * -22.5F);
         }

         this.framed = framed;
         return true;
      } else {
         return false;
      }
   }

   public ItemInteractionResult handleInteraction(
      BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit, ItemStack itemstack
   ) {
      Item item = itemstack.getItem();
      boolean emptyHand = itemstack.isEmpty();
      boolean isSneaking = player.isShiftKeyDown() && emptyHand;
      boolean ind = this.getClickedSignIndex(hit.getLocation());
      if (hit.getDirection().getAxis() != Axis.Y) {
         SignPostBlockTile.Sign sign = this.getSign(ind);
         if (!sign.active && item instanceof SignPostItem) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         if (isSneaking) {
            sign.toggleDirection();
            this.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
            level.playSound(null, pos, ModSounds.BLOCK_ROTATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.CONSUME;
         }

         if (item instanceof CompassItem && !state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            BlockPos pointingPos = getCompassTrackedPos(level, itemstack);
            if (pointingPos != null) {
               if (sign.active) {
                  sign.pointToward(pos, pointingPos);
                  level.playSound(null, pos, ModSounds.BLOCK_ROTATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
               }

               this.setChanged();
               level.sendBlockUpdated(pos, state, state, 3);
               return ItemInteractionResult.CONSUME;
            }

            return ItemInteractionResult.FAIL;
         }

         if (CompatHandler.FRAMEDBLOCKS && this.framed) {
            boolean success = FramedBlocksCompat.interactWithFramedSignPost(this, player, handIn, itemstack, level, pos);
            if (success) {
               return ItemInteractionResult.CONSUME;
            }
         }
      }

      return this.textHolderInteract(this, ind ? 0 : 1, player, handIn, itemstack, hit.getDirection(), hit.getLocation());
   }

   public boolean getClickedSignIndex(Vec3 hit) {
      double y = hit.y;
      if (y < 0.0) {
         y += 1 - (int)y;
      } else {
         y -= (int)y;
      }

      return y > 0.5;
   }

   public SignPostBlockTile.Sign getClickedSign(Vec3 hit) {
      return this.getSign(this.getClickedSignIndex(hit));
   }

   public boolean isWaxed() {
      return this.isWaxed;
   }

   public void setWaxed(boolean waxed) {
      this.isWaxed = waxed;
   }

   public UUID getCurrentUser() {
      return this.playerWhoMayEdit;
   }

   public void setCurrentUser(UUID playerWhoMayEdit) {
      this.playerWhoMayEdit = playerWhoMayEdit;
   }

   public static final class Sign {
      public final TextHolder text;
      private boolean active;
      private boolean left;
      private float yaw;
      private Vec3 signNormal;
      private WoodType woodType;

      private Sign(boolean active, boolean left, float yaw, WoodType woodType) {
         this.setYaw(yaw);
         this.active = active;
         this.left = left;
         this.woodType = woodType;
         this.text = new TextHolder(1, 90);
      }

      public void load(CompoundTag compound, Provider registries, BlockPos pos) {
         this.active = compound.getBoolean("Active");
         this.left = compound.getBoolean("Left");
         this.setYaw(compound.getFloat("Yaw"));
         this.woodType = (WoodType)WoodTypeRegistry.INSTANCE.get(ResourceLocation.parse(compound.getString("WoodType")));
         this.text.load(compound, registries, pos);
      }

      public CompoundTag save(Provider registries) {
         CompoundTag compound = new CompoundTag();
         compound.putFloat("Yaw", this.yaw);
         compound.putBoolean("Left", this.left);
         compound.putBoolean("Active", this.active);
         compound.putString("WoodType", this.woodType.toString());
         this.text.save(compound, registries);
         return compound;
      }

      public void pointToward(BlockPos myPos, BlockPos targetPos) {
         float yaw = (float)(Math.atan2((double)targetPos.getX() - myPos.getX(), (double)targetPos.getZ() - myPos.getZ()) * 180.0F / (float)Math.PI);
         yaw = Mth.wrapDegrees(yaw - (this.left ? 180 : 0));
         this.setYaw(yaw);
      }

      private float getPointing() {
         return Mth.wrapDegrees(-this.yaw - (this.left ? 180 : 0));
      }

      private void setYaw(float yaw) {
         this.yaw = yaw;
         this.signNormal = new Vec3(-1.0, 0.0, 0.0).yRot(this.yaw * (float) (Math.PI / 180.0));
      }

      private void rotateBy(float angle, boolean constrainAngle) {
         float yaw = Mth.wrapDegrees(this.yaw + angle);
         if (constrainAngle) {
            yaw -= yaw % 22.5F;
         }

         this.setYaw(yaw);
      }

      public void setActive(boolean active) {
         this.active = active;
      }

      public void setLeft(boolean left) {
         this.left = left;
      }

      public void setWoodType(WoodType woodType) {
         this.woodType = woodType;
      }

      public boolean active() {
         return this.active;
      }

      public boolean left() {
         return this.left;
      }

      public float yaw() {
         return this.yaw;
      }

      public Vec3 getNormal() {
         return this.signNormal;
      }

      public WoodType woodType() {
         return this.woodType;
      }

      public void toggleDirection() {
         this.left = !this.left;
      }

      public ItemStack getItem() {
         return new ItemStack((ItemLike)ModRegistry.WAY_SIGN_ITEMS.get(this.woodType));
      }
   }
}
