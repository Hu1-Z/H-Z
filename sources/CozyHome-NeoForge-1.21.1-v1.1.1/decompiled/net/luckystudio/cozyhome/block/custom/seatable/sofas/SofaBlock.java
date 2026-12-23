package net.luckystudio.cozyhome.block.custom.seatable.sofas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SofaBlock extends AbstractSeatBlock {
   public static final MapCodec<SofaBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(SofaBlock.SofaType.CODEC.fieldOf("kind").forGetter(SofaBlock::getSofaType), propertiesCodec()).apply(instance, SofaBlock::new)
   );
   public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
   private static final VoxelShape BASE_SHAPE = box(0.0, 2.0, 0.0, 16.0, 8.0, 16.0);
   private final SofaBlock.SofaType type;

   public SofaBlock(SofaBlock.SofaType SofaType, Properties settings) {
      super(settings);
      this.defaultBlockState().setValue(ROTATION, 0);
      this.type = SofaType;
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SofaBlockEntity(pos, state);
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      if (world.getBlockEntity(pos) instanceof SofaBlockEntity sofaBlockEntity) {
         int color = DyedItemColor.getOrDefault(itemStack, -17170434);
         DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(color, false)).build();
         sofaBlockEntity.setComponents(components);
         sofaBlockEntity.setChanged();
         world.sendBlockUpdated(pos, state, state, 0);
      }

      super.setPlacedBy(world, pos, state, placer, itemStack);
   }

   @Override
   protected MapCodec<? extends AbstractSeatBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ROTATION});
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      boolean isSneaking = ctx.getPlayer().isShiftKeyDown();
      int rotationOffset = isSneaking ? 180 : 0;
      return (BlockState)super.getStateForPlacement(ctx).setValue(ROTATION, RotationSegment.convertToSegment(ctx.getRotation() + rotationOffset));
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BASE_SHAPE;
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (world.getBlockEntity(pos) instanceof SofaBlockEntity sofaBlockEntity) {
         if (stack.getItem() instanceof DyeItem dyeItem) {
            int itemColor = dyeItem.getDyeColor().getTextureDiffuseColor();
            int blockColor = ModColorHandler.getBlockColor(sofaBlockEntity, -17170434);
            int newColor = ARGB32.average(blockColor, itemColor);
            if (blockColor == newColor) {
               player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
               return ItemInteractionResult.SUCCESS;
            }

            DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(newColor, false)).build();
            sofaBlockEntity.setComponents(components);
            stack.consume(1, player);
            sofaBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 0);
            return ItemInteractionResult.SUCCESS;
         }

         ItemStack storedItem = sofaBlockEntity.getTheItem();
         if (stack.getItem() instanceof CushionItem && !stack.isEmpty() && storedItem.isEmpty()) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            ItemStack itemStack2 = stack.consumeAndReturn(1, player);
            if (sofaBlockEntity.isEmpty()) {
               sofaBlockEntity.setTheItem(itemStack2);
            }

            if (sofaBlockEntity.getTheItem() == ModItems.HAY_CUSHION.getDefaultInstance()) {
               world.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               world.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            sofaBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }

         if (sofaBlockEntity.isEmpty() || stack.getItem() != Items.SHEARS) {
            return super.useItemOn(stack, state, world, pos, player, hand, hit);
         }

         ItemStack storedStack = sofaBlockEntity.getTheItem();
         ItemStack itemToGive = storedStack.copy();
         if (player.getInventory().add(itemToGive)) {
            storedStack.shrink(1);
            if (storedStack.isEmpty()) {
               sofaBlockEntity.setTheItem(ItemStack.EMPTY);
            }

            world.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            sofaBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   public SofaBlock.SofaType getSofaType() {
      return this.type;
   }

   protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      Containers.dropContentsOnDestroy(state, newState, world, pos);
      super.onRemove(state, world, pos, newState, moved);
   }

   public void fallOn(Level world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      super.fallOn(world, state, pos, entity, fallDistance * 0.5F);
   }

   public void updateEntityAfterFallOn(BlockGetter world, Entity entity) {
      if (entity.isSuppressingBounce()) {
         super.updateEntityAfterFallOn(world, entity);
      } else {
         this.bounceEntity(entity);
      }
   }

   private void bounceEntity(Entity entity) {
      Vec3 vec3d = entity.getDeltaMovement();
      if (vec3d.y < 0.0) {
         double d = entity instanceof LivingEntity ? 1.0 : 0.8;
         entity.setDeltaMovement(vec3d.x, -vec3d.y * 0.66F * d, vec3d.z);
      }
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ModProperties.setSeatRotationFromRotation(state);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(ROTATION, rotation.rotate((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return (BlockState)state.setValue(ROTATION, mirror.mirror((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   public interface SofaType extends StringRepresentable {
      Map<String, SofaBlock.SofaType> TYPES = new Object2ObjectArrayMap();
      Codec<SofaBlock.SofaType> CODEC = Codec.stringResolver(StringRepresentable::getSerializedName, TYPES::get);
   }

   public enum Type implements SofaBlock.SofaType {
      OAK("oak"),
      SPRUCE("spruce"),
      BIRCH("birch"),
      JUNGLE("jungle"),
      ACACIA("acacia"),
      DARK_OAK("dark_oak"),
      MANGROVE("mangrove"),
      CHERRY("cherry"),
      BAMBOO("bamboo"),
      CRIMSON("crimson"),
      WARPED("warped"),
      QUARTZ("quartz"),
      PRINCESS("princess"),
      IRON("iron"),
      GLASS("iron"),
      UNDEAD("undead"),
      OMINOUS("ominous");

      private final String id;

      Type(final String id) {
         this.id = id;
         TYPES.put(id, this);
      }

      public String getSerializedName() {
         return this.id;
      }
   }
}
