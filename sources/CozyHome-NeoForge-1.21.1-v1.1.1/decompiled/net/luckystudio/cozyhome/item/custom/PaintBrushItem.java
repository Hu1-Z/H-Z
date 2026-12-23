package net.luckystudio.cozyhome.item.custom;

import java.util.List;
import net.luckystudio.cozyhome.block.custom.lamps.LampBlockEntity;
import net.luckystudio.cozyhome.block.custom.restored.TentBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntity;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class PaintBrushItem extends BrushItem {
   private static final ChatFormatting CAPTION = ChatFormatting.GRAY;

   public PaintBrushItem(Properties settings) {
      super(settings);
   }

   public InteractionResult useOn(UseOnContext context) {
      ItemStack stack = context.getItemInHand();
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = world.getBlockState(pos);
      BlockEntity blockEntity = world.getBlockEntity(pos);
      DyedItemColor brushColorComponent = (DyedItemColor)stack.get(DataComponents.DYED_COLOR);
      if (brushColorComponent != null && isPaintable(blockEntity)) {
         int brushColor = ARGB32.opaque(brushColorComponent.rgb());
         int defaultColor = blockEntity instanceof TentBlockEntity ? -393218 : -17170434;
         int blockColor = ModColorHandler.getBlockColor(blockEntity, defaultColor);
         if (!world.isClientSide()) {
            Player player = context.getPlayer();
            if (blockColor == brushColor) {
               if (player != null) {
                  player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
               }

               return InteractionResult.SUCCESS;
            }

            DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(brushColor, false)).build();
            blockEntity.setComponents(components);
            if (blockEntity instanceof TentBlockEntity tentBlockEntity) {
               tentBlockEntity.syncColorUpdate();
            } else {
               blockEntity.setChanged();
               world.sendBlockUpdated(pos, state, state, 3);
            }

            world.playSound(player, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useOn(context);
      }
   }

   private static boolean isPaintable(BlockEntity blockEntity) {
      return blockEntity instanceof SofaBlockEntity
         || blockEntity instanceof CouchBlockEntity
         || blockEntity instanceof LampBlockEntity
         || blockEntity instanceof TentBlockEntity;
   }

   public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
      if (remainingUseTicks >= 0 && user instanceof Player playerEntity) {
         HitResult hitResult = this.getHitResult(playerEntity);
         if (hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() == Type.BLOCK) {
            int i = this.getUseDuration(stack, user) - remainingUseTicks + 1;
            boolean bl = i % 10 == 5;
            if (bl) {
               BlockPos blockPos = blockHitResult.getBlockPos();
               BlockState blockState = world.getBlockState(blockPos);
               HumanoidArm arm = user.getUsedItemHand() == InteractionHand.MAIN_HAND ? playerEntity.getMainArm() : playerEntity.getMainArm().getOpposite();
               if (blockState.shouldSpawnTerrainParticles() && blockState.getRenderShape() != RenderShape.INVISIBLE) {
                  this.addDustParticles(world, blockHitResult, blockState, user.getViewVector(0.0F), arm);
               }

               SoundEvent soundEvent;
               if (blockState.getBlock() instanceof BrushableBlock brushableBlock) {
                  soundEvent = brushableBlock.getBrushSound();
               } else {
                  soundEvent = SoundEvents.BRUSH_GENERIC;
               }

               world.playSound(playerEntity, blockPos, soundEvent, SoundSource.BLOCKS);
               if (!world.isClientSide() && world.getBlockEntity(blockPos) instanceof BrushableBlockEntity brushableBlockEntity) {
                  boolean bl2 = brushableBlockEntity.brush(world.getGameTime(), playerEntity, blockHitResult.getDirection());
                  if (bl2) {
                     EquipmentSlot equipmentSlot = stack.equals(playerEntity.getItemBySlot(EquipmentSlot.OFFHAND))
                        ? EquipmentSlot.OFFHAND
                        : EquipmentSlot.MAINHAND;
                     stack.hurtAndBreak(1, user, equipmentSlot);
                  }
               }
            }

            return;
         }

         user.releaseUsingItem();
      } else {
         user.releaseUsingItem();
      }
   }

   private HitResult getHitResult(Player user) {
      return ProjectileUtil.getHitResultOnViewVector(user, entity -> !entity.isSpectator() && entity.isPickable(), user.blockInteractionRange());
   }

   private void addDustParticles(Level world, BlockHitResult hitResult, BlockState state, Vec3 userRotation, HumanoidArm arm) {
      double d = 3.0;
      int i = arm == HumanoidArm.RIGHT ? 1 : -1;
      int j = world.getRandom().nextInt(7, 12);
      BlockParticleOption blockStateParticleEffect = new BlockParticleOption(ParticleTypes.BLOCK, state);
      Direction direction = hitResult.getDirection();
      PaintBrushItem.DustParticlesOffset dustParticlesOffset = PaintBrushItem.DustParticlesOffset.fromSide(userRotation, direction);
      Vec3 vec3d = hitResult.getLocation();

      for (int k = 0; k < j; k++) {
         world.addParticle(
            blockStateParticleEffect,
            vec3d.x - (direction == Direction.WEST ? 1.0E-6F : 0.0F),
            vec3d.y,
            vec3d.z - (direction == Direction.NORTH ? 1.0E-6F : 0.0F),
            dustParticlesOffset.xd() * i * 3.0 * world.getRandom().nextDouble(),
            0.0,
            dustParticlesOffset.zd() * i * 3.0 * world.getRandom().nextDouble()
         );
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.combine_with_dye_then_interact").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("tooltip.cozyhome.on_interacted_with_dyeable_block").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.sets_block_color")));
   }

   record DustParticlesOffset(double xd, double yd, double zd) {
      public static PaintBrushItem.DustParticlesOffset fromSide(Vec3 userRotation, Direction side) {
         double d = 0.0;

         return switch (side) {
            case DOWN, UP -> new PaintBrushItem.DustParticlesOffset(userRotation.z(), 0.0, -userRotation.x());
            case NORTH -> new PaintBrushItem.DustParticlesOffset(1.0, 0.0, -0.1);
            case SOUTH -> new PaintBrushItem.DustParticlesOffset(-1.0, 0.0, 0.1);
            case WEST -> new PaintBrushItem.DustParticlesOffset(-0.1, 0.0, -1.0);
            case EAST -> new PaintBrushItem.DustParticlesOffset(0.1, 0.0, 1.0);
            default -> throw new MatchException(null, null);
         };
      }
   }
}
