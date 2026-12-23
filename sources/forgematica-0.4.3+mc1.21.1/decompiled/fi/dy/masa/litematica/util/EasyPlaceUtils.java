package fi.dy.masa.litematica.util;

import com.mojang.blaze3d.platform.InputConstants.Key;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.mixin.input.IMixinKeyBinding;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.game.PlacementUtils;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class EasyPlaceUtils {
   private static final List<EasyPlaceUtils.PositionCache> EASY_PLACE_POSITIONS = new ArrayList<>();
   private static final HashMap<Block, Boolean> HAS_USE_ACTION_CACHE = new HashMap<>();
   private static boolean isHandling;
   private static boolean isFirstClickEasyPlace;
   private static boolean isFirstClickPlacementRestriction;
   private static long easyPlaceLastPickBlockTime = System.nanoTime();

   public static boolean isHandling() {
      return isHandling;
   }

   public static void setHandling(boolean handling) {
      isHandling = handling;
   }

   public static void setIsFirstClick() {
      if (shouldDoEasyPlaceActions()) {
         isFirstClickEasyPlace = true;
      }

      if (Configs.Generic.PLACEMENT_RESTRICTION.getBooleanValue()) {
         isFirstClickPlacementRestriction = true;
      }
   }

   private static boolean hasUseAction(Block block) {
      Boolean val = HAS_USE_ACTION_CACHE.get(block);
      if (val == null) {
         try {
            String name = Block.class.getSimpleName().equals("Block") ? "onUse" : "a";
            Method method = block.getClass().getMethod(name, BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class);
            Method baseMethod = Block.class.getMethod(name, BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class);
            val = !method.equals(baseMethod);
         } catch (Exception e) {
            Litematica.LOGGER.warn("EasyPlaceUtils: Failed to reflect method Block::onUse", e);
            val = false;
         }

         HAS_USE_ACTION_CACHE.put(block, val);
      }

      return val;
   }

   public static boolean shouldDoEasyPlaceActions() {
      return false;
   }

   public static void easyPlaceOnUseTick() {
      Key useKey = ((IMixinKeyBinding)Minecraft.getInstance().options.keyUse).litematica_getBoundKey();
      if (!isHandling
         && Configs.Generic.EASY_PLACE_HOLD_ENABLED.getBooleanValue()
         && shouldDoEasyPlaceActions()
         && Hotkeys.EASY_PLACE_ACTIVATION.getKeybind().isKeybindHeld()) {
         isHandling = true;
         handleEasyPlace();
         isHandling = false;
      }
   }

   public static boolean handleEasyPlaceWithMessage() {
      if (isHandling()) {
         return false;
      }

      isHandling = true;
      InteractionResult result = handleEasyPlace();
      isHandling = false;
      if (isFirstClickEasyPlace && result == InteractionResult.FAIL) {
         InfoUtils.printActionbarMessage("litematica.message.easy_place_fail", new Object[0]);
      }

      isFirstClickEasyPlace = false;
      return result != InteractionResult.PASS;
   }

   public static void onRightClickTail() {
      if (isFirstClickEasyPlace) {
         handleEasyPlaceWithMessage();
      }
   }

   @Nullable
   private static BlockHitResult getTargetPosition(@Nullable RayTraceUtils.RayTraceWrapper traceWrapper) {
      Minecraft mc = Minecraft.getInstance();
      BlockPos overriddenPos = Registry.BLOCK_PLACEMENT_POSITION_HANDLER.getCurrentPlacementPosition();
      if (overriddenPos != null) {
         if (mc.player == null) {
            return null;
         }

         double reach = mc.player.blockInteractionRange();
         Entity entity = mc.getCameraEntity();
         BlockHitResult trace = RayTraceUtils.traceToPositions(Collections.singletonList(overriddenPos), entity, reach);
         BlockPos pos = overriddenPos;
         Vec3 hitPos;
         Direction side;
         if (trace != null && trace.getType() == Type.BLOCK) {
            hitPos = trace.getLocation();
            side = trace.getDirection();
         } else {
            hitPos = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            side = Direction.UP;
         }

         return new BlockHitResult(hitPos, side, pos, false);
      } else {
         return traceWrapper != null && traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK
            ? traceWrapper.getBlockHitResult()
            : null;
      }
   }

   @Nullable
   private static BlockHitResult getAdjacentClickPosition(BlockPos targetPos) {
      Minecraft mc = Minecraft.getInstance();
      Level world = mc.level;
      if (mc.player == null) {
         return null;
      }

      double reach = mc.player.blockInteractionRange();
      Entity entity = mc.getCameraEntity();
      if (entity != null && world != null) {
         HitResult traceVanilla = fi.dy.masa.malilib.util.game.RayTraceUtils.getRayTraceFromEntity(world, entity, Fluid.NONE, false, reach);
         if (traceVanilla.getType() == Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)traceVanilla;
            BlockPos posVanilla = blockHitResult.getBlockPos();
            if (!PlacementUtils.isReplaceable(world, posVanilla, false) && targetPos.equals(posVanilla.relative(blockHitResult.getDirection()))) {
               return new BlockHitResult(blockHitResult.getLocation(), ((BlockHitResult)traceVanilla).getDirection(), posVanilla, false);
            }
         }

         for (Direction side : Direction.values()) {
            BlockPos posSide = targetPos.relative(side);
            if (!PlacementUtils.isReplaceable(world, posSide, false)) {
               Vec3 hitPos = getHitPositionForSidePosition(posSide, side);
               return new BlockHitResult(hitPos, side.getOpposite(), posSide, false);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static Vec3 getHitPositionForSidePosition(BlockPos posSide, Direction sideFromTarget) {
      Axis axis = sideFromTarget.getAxis();
      double x = posSide.getX() + 0.5 - sideFromTarget.getStepX() * 0.5;
      double y = posSide.getY() + (axis == Axis.Y ? (sideFromTarget == Direction.DOWN ? 1.0 : 0.0) : 0.0);
      double z = posSide.getZ() + 0.5 - sideFromTarget.getStepZ() * 0.5;
      return new Vec3(x, y, z);
   }

   @Nullable
   private static BlockHitResult getClickPosition(BlockHitResult targetPosition, BlockState stateSchematic, BlockState stateClient) {
      boolean isSlab = stateSchematic.getBlock() instanceof SlabBlock;
      if (isSlab) {
         return getClickPositionForSlab(targetPosition, stateSchematic, stateClient);
      }

      BlockPos targetBlockPos = targetPosition.getBlockPos();
      boolean requireAdjacent = false;
      return requireAdjacent ? getAdjacentClickPosition(targetBlockPos) : targetPosition;
   }

   @Nullable
   private static BlockHitResult getClickPositionForSlab(BlockHitResult targetPosition, BlockState stateSchematic, BlockState stateClient) {
      Minecraft mc = Minecraft.getInstance();
      SlabBlock slab = (SlabBlock)stateSchematic.getBlock();
      BlockPos targetBlockPos = targetPosition.getBlockPos();
      Level worldClient = mc.level;
      boolean isDouble = ((SlabType)stateSchematic.getValue(SlabBlock.TYPE)).equals(SlabType.DOUBLE);
      if (isDouble) {
         if (clientBlockIsSameMaterialSingleSlab(stateSchematic, stateClient)) {
            boolean isTop = stateClient.getValue(SlabBlock.TYPE) == SlabType.TOP;
            Direction side = isTop ? Direction.DOWN : Direction.UP;
            Vec3 hitPos = targetPosition.getLocation();
            return new BlockHitResult(new Vec3(hitPos.x, targetBlockPos.getY() + 0.5, hitPos.z), side, targetBlockPos, false);
         }

         if (PlacementUtils.isReplaceable(worldClient, targetBlockPos, true)) {
            BlockHitResult pos = getClickPositionForSlabHalf(targetPosition, stateSchematic, false, worldClient);
            return pos != null ? pos : getClickPositionForSlabHalf(targetPosition, stateSchematic, true, worldClient);
         }
      } else if (!isDouble && PlacementUtils.isReplaceable(worldClient, targetBlockPos, true)) {
         boolean isTop = stateSchematic.getValue(SlabBlock.TYPE) == SlabType.TOP;
         return getClickPositionForSlabHalf(targetPosition, stateSchematic, isTop, worldClient);
      }

      return null;
   }

   @Nullable
   private static BlockHitResult getClickPositionForSlabHalf(BlockHitResult targetPosition, BlockState stateSchematic, boolean isTop, Level worldClient) {
      BlockPos targetBlockPos = targetPosition.getBlockPos();
      boolean requireAdjacent = false;
      if (!requireAdjacent) {
         Direction clickSide = isTop ? Direction.DOWN : Direction.UP;
         boolean isReplaceable = PlacementUtils.isReplaceable(worldClient, targetBlockPos, false);
         if (isReplaceable) {
            BlockPos posOffset = targetBlockPos.relative(clickSide);
            BlockState stateSide = worldClient.getBlockState(posOffset);
            if (!clientBlockIsSameMaterialSingleSlab(stateSchematic, stateSide)) {
               Vec3 hitPos = targetPosition.getLocation();
               return new BlockHitResult(new Vec3(hitPos.x, targetBlockPos.getY() + 0.5, hitPos.z), clickSide, targetBlockPos, false);
            }
         } else if (worldClient.getBlockState(targetBlockPos).liquid()
            && canClickOnAdjacentBlockToPlaceSingleSlabAt(targetBlockPos, stateSchematic, clickSide.getOpposite(), worldClient)) {
            BlockPos pos = targetBlockPos.relative(clickSide.getOpposite());
            Vec3 hitPos = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            return new BlockHitResult(hitPos, clickSide, pos, false);
         }
      }

      return getAdjacentClickPositionForSlab(targetBlockPos, stateSchematic, isTop, worldClient);
   }

   @Nullable
   private static BlockHitResult getAdjacentClickPositionForSlab(BlockPos targetBlockPos, BlockState stateSchematic, boolean isTop, Level worldClient) {
      Direction clickSide = isTop ? Direction.DOWN : Direction.UP;
      Direction clickSideOpposite = clickSide.getOpposite();
      BlockPos posSide = targetBlockPos.relative(clickSideOpposite);
      if (canClickOnAdjacentBlockToPlaceSingleSlabAt(targetBlockPos, stateSchematic, clickSideOpposite, worldClient)) {
         return new BlockHitResult(getHitPositionForSidePosition(posSide, clickSideOpposite), clickSide, posSide, false);
      }

      for (Direction side : Direction.values()) {
         if (canClickOnAdjacentBlockToPlaceSingleSlabAt(targetBlockPos, stateSchematic, side, worldClient)) {
            posSide = targetBlockPos.relative(side);
            Vec3 hitPos = getHitPositionForSidePosition(posSide, side);
            double y = isTop ? 0.9 : 0.1;
            return new BlockHitResult(new Vec3(hitPos.x, posSide.getY() + y, hitPos.z), side.getOpposite(), posSide, false);
         }
      }

      return null;
   }

   private static boolean canClickOnAdjacentBlockToPlaceSingleSlabAt(BlockPos targetBlockPos, BlockState targetState, Direction side, Level worldClient) {
      BlockPos posSide = targetBlockPos.relative(side);
      BlockState stateSide = worldClient.getBlockState(posSide);
      return !PlacementUtils.isReplaceable(worldClient, posSide, false)
         && (
            side.getAxis() != Axis.Y
               || !clientBlockIsSameMaterialSingleSlab(targetState, stateSide)
               || stateSide.getValue(SlabBlock.TYPE) != targetState.getValue(SlabBlock.TYPE)
         );
   }

   private static InteractionResult handleEasyPlace() {
      Minecraft mc = Minecraft.getInstance();
      Entity entity = mc.getCameraEntity();
      ClientLevel world = mc.level;
      double reach = mc.player.blockInteractionRange();
      RayTraceUtils.RayTraceWrapper traceWrapper = RayTraceUtils.getGenericTrace(world, entity, reach, true, true, true);
      BlockHitResult targetPosition = getTargetPosition(traceWrapper);
      if (targetPosition == null) {
         if (traceWrapper != null && traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.VANILLA_BLOCK) {
            return placementRestrictionInEffect() ? InteractionResult.FAIL : InteractionResult.PASS;
         } else {
            return InteractionResult.PASS;
         }
      } else {
         BlockPos targetBlockPos = targetPosition.getBlockPos();
         Level schematicWorld = SchematicWorldHandler.getSchematicWorld();
         BlockState stateSchematic = schematicWorld.getBlockState(targetBlockPos);
         BlockState stateClient = world.getBlockState(targetBlockPos);
         ItemStack requiredStack = MaterialCache.getInstance().getRequiredBuildItemForState(stateSchematic);
         if (stateSchematic.is(BlockTags.AIR)) {
            return InteractionResult.FAIL;
         }

         if (stateSchematic != stateClient
            && !requiredStack.isEmpty()
            && !easyPlaceIsPositionCached(targetBlockPos)
            && !easyPlaceIsTooFast()
            && canPlaceBlock(targetBlockPos, world, stateSchematic, stateClient)) {
            BlockHitResult clickPosition = getClickPosition(targetPosition, stateSchematic, stateClient);
            InteractionHand hand = PickBlockUtils.doPickBlockForStack(requiredStack);
            if (clickPosition != null && hand != null) {
               boolean isSlab = stateSchematic.getBlock() instanceof SlabBlock;
               boolean usingAdjacentClickPosition = !clickPosition.getBlockPos().equals(targetBlockPos);
               BlockPos clickPos = clickPosition.getBlockPos();
               Vec3 hitPos = clickPosition.getLocation();
               Direction side = clickPosition.getDirection();
               Direction sideOrig = targetPosition.getDirection();
               EasyPlaceProtocol protocol = PlacementHandler.getEffectiveProtocolVersion();
               double traceMaxRange = Configs.Generic.EASY_PLACE_VANILLA_REACH.getBooleanValue() ? 4.5 : 6.0;
               HitResult traceVanilla = RayTraceUtils.getRayTraceFromEntity(mc.level, mc.player, false, traceMaxRange);
               if ((protocol == EasyPlaceProtocol.NONE || protocol == EasyPlaceProtocol.SLAB_ONLY)
                  && traceVanilla != null
                  && traceVanilla.getType() == Type.BLOCK) {
                  BlockHitResult hitResult = (BlockHitResult)traceVanilla;
                  BlockPos posVanilla = hitResult.getBlockPos();
                  Direction sideVanilla = hitResult.getDirection();
                  BlockState stateVanilla = mc.level.getBlockState(posVanilla);
                  Vec3 hit = traceVanilla.getLocation();
                  BlockPlaceContext ctx = new BlockPlaceContext(new UseOnContext(mc.player, hand, hitResult));
                  if (!stateVanilla.canBeReplaced(ctx)) {
                     posVanilla = posVanilla.relative(sideVanilla);
                     if (targetBlockPos.equals(posVanilla)) {
                        hitPos = hit;
                        sideOrig = sideVanilla;
                     }
                  }
               }

               if (!usingAdjacentClickPosition && !isSlab) {
                  side = WorldUtils.applyPlacementFacing(stateSchematic, side, stateClient);
                  if (!stateClient.canSurvive(world, targetBlockPos) && stateClient.liquid()) {
                     clickPos = clickPos.relative(side, -1);
                  }
               }

               WorldUtils.PlacementProtocolData placementData = WorldUtils.applyPlacementProtocolAll(clickPos, stateSchematic, hitPos);
               if (placementData.mustFail) {
                  return InteractionResult.FAIL;
               }

               if (placementData.handled) {
                  clickPos = placementData.pos;
                  side = placementData.side;
                  hitPos = placementData.hitVec;
               }

               if (protocol == EasyPlaceProtocol.V3) {
                  hitPos = WorldUtils.applyPlacementProtocolV3(clickPos, stateSchematic, hitPos);
               } else if (protocol == EasyPlaceProtocol.V2 && !isSlab) {
                  hitPos = WorldUtils.applyCarpetProtocolHitVec(clickPos, stateSchematic, hitPos);
               } else if (protocol == EasyPlaceProtocol.SLAB_ONLY) {
                  hitPos = WorldUtils.applyBlockSlabProtocol(clickPos, stateSchematic, hitPos);
               }

               stateClient = world.getBlockState(clickPos);
               boolean needsSneak = hasUseAction(stateClient.getBlock());
               boolean didFakeSneak = needsSneak && EntityUtils.setFakedSneakingState(true);
               Player player = mc.player;
               cacheEasyPlacePosition(clickPos);
               BlockHitResult hitResult = new BlockHitResult(hitPos, side, clickPos, false);
               InteractionResult result = mc.gameMode.useItemOn(mc.player, hand, hitResult);
               if (result == InteractionResult.PASS) {
                  if (InteractionResult.SUCCESS.shouldSwing() && Configs.Generic.EASY_PLACE_SWING_HAND.getBooleanValue()) {
                     player.swing(hand);
                  }

                  mc.getEntityRenderDispatcher().getItemInHandRenderer().itemUsed(hand);
                  if (isSlab && ((SlabType)stateSchematic.getValue(SlabBlock.TYPE)).equals(SlabType.DOUBLE)) {
                     stateClient = world.getBlockState(clickPos);
                     if (stateClient.getBlock() instanceof SlabBlock
                        && !((SlabType)stateClient.getValue(SlabBlock.TYPE)).equals(SlabType.DOUBLE)
                        && stateClient.getBlock() instanceof SlabBlock
                        && stateClient.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
                        side = applyPlacementFacing(stateSchematic, sideOrig, stateClient);
                        hitResult = new BlockHitResult(hitPos, side, clickPos, false);
                        mc.gameMode.useItemOn(mc.player, hand, hitResult);
                     }
                  }

                  if (didFakeSneak) {
                     EntityUtils.setFakedSneakingState(false);
                  }

                  return InteractionResult.SUCCESS;
               } else {
                  return InteractionResult.PASS;
               }
            } else {
               return InteractionResult.FAIL;
            }
         } else {
            return InteractionResult.FAIL;
         }
      }
   }

   private static boolean clientBlockIsSameMaterialSingleSlab(BlockState stateSchematic, BlockState stateClient) {
      Block blockSchematic = stateSchematic.getBlock();
      Block blockClient = stateClient.getBlock();
      if (blockSchematic instanceof SlabBlock && blockClient instanceof SlabBlock && !((SlabType)stateClient.getValue(SlabBlock.TYPE)).equals(SlabType.DOUBLE)) {
         SlabType propSchematic = (SlabType)stateSchematic.getValue(SlabBlock.TYPE);
         SlabType propClient = (SlabType)stateClient.getValue(SlabBlock.TYPE);
         return propSchematic == propClient && stateSchematic.getValue(SlabBlock.TYPE) == stateClient.getValue(SlabBlock.TYPE);
      } else {
         return false;
      }
   }

   private static boolean canPlaceBlock(BlockPos targetPos, Level worldClient, BlockState stateSchematic, BlockState stateClient) {
      boolean isSlab = stateSchematic.getBlock() instanceof SlabBlock;
      return !isSlab
         ? PlacementUtils.isReplaceable(worldClient, targetPos, true)
         : PlacementUtils.isReplaceable(worldClient, targetPos, true)
            || ((SlabType)stateSchematic.getValue(SlabBlock.TYPE)).equals(SlabType.DOUBLE) && clientBlockIsSameMaterialSingleSlab(stateSchematic, stateClient);
   }

   private static Vec3 applyCarpetProtocolHitVec(BlockPos pos, BlockState state, Vec3 hitVecIn) {
      double x = hitVecIn.x;
      double y = hitVecIn.y;
      double z = hitVecIn.z;
      Block block = state.getBlock();
      Optional<Direction> facingOptional = fi.dy.masa.malilib.util.game.BlockUtils.getFirstPropertyFacingValue(state);
      if (facingOptional.isPresent()) {
         x = facingOptional.get().ordinal() + 2 + pos.getX();
      }

      if (block instanceof RepeaterBlock) {
         x += (state.getValue(RepeaterBlock.DELAY) - 1) * 10;
      } else if (block instanceof TrapDoorBlock && state.getValue(TrapDoorBlock.HALF) == Half.TOP) {
         x += 10.0;
      } else if (block instanceof ComparatorBlock && state.getValue(ComparatorBlock.MODE) == ComparatorMode.SUBTRACT) {
         x += 10.0;
      } else if (block instanceof StairBlock && state.getValue(StairBlock.HALF) == Half.TOP) {
         x += 10.0;
      }

      return new Vec3(x, y, z);
   }

   private static Direction applyPlacementFacing(BlockState stateSchematic, Direction side, BlockState stateClient) {
      Optional<DirectionProperty> propOptional = fi.dy.masa.malilib.util.game.BlockUtils.getFirstDirectionProperty(stateSchematic);
      if (propOptional.isPresent()) {
         side = ((Direction)stateSchematic.getValue((Property)propOptional.get())).getOpposite();
      }

      return side;
   }

   public static boolean handlePlacementRestriction() {
      boolean cancel = placementRestrictionInEffect();
      if (cancel && isFirstClickPlacementRestriction) {
         InfoUtils.printActionbarMessage("litematica.message.placement_restriction_fail", new Object[0]);
      }

      isFirstClickPlacementRestriction = false;
      return cancel;
   }

   private static boolean placementRestrictionInEffect() {
      Minecraft mc = Minecraft.getInstance();
      Entity entity = mc.getCameraEntity();
      Level world = mc.level;
      if (world != null && mc.player != null && entity != null) {
         double reach = mc.player.blockInteractionRange();
         HitResult trace = fi.dy.masa.malilib.util.game.RayTraceUtils.getRayTraceFromEntity(world, entity, Fluid.NONE, false, reach);
         if (trace.getType() == Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)trace;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState stateClient = world.getBlockState(pos);
            if (!stateClient.canSurvive(world, pos)) {
               pos = pos.relative(blockHitResult.getDirection());
               stateClient = world.getBlockState(pos);
            }

            if (!isPositionWithinRangeOfSchematicRegions(pos, 2)) {
               return false;
            } else if (!stateClient.canSurvive(world, pos) && !stateClient.liquid()) {
               return true;
            } else {
               Level worldSchematic = SchematicWorldHandler.getSchematicWorld();
               LayerRange range = DataManager.getRenderLayerRange();
               if (!worldSchematic.isEmptyBlock(pos) && range.isPositionWithinRange(pos)) {
                  BlockState stateSchematic = worldSchematic.getBlockState(pos);
                  ItemStack stack = MaterialCache.getInstance().getRequiredBuildItemForState(stateSchematic);
                  return stack.isEmpty() || EntityUtils.getUsedHandForItem(mc.player, stack, true) == null;
               } else {
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isPositionWithinRangeOfSchematicRegions(BlockPos pos, int range) {
      SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();
      int minCX = pos.getX() - range >> 4;
      int minCY = pos.getY() - range >> 4;
      int minCZ = pos.getZ() - range >> 4;
      int maxCX = pos.getX() + range >> 4;
      int maxCY = pos.getY() + range >> 4;
      int maxCZ = pos.getZ() + range >> 4;
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();

      for (int cy = minCY; cy <= maxCY; cy++) {
         for (int cz = minCZ; cz <= maxCZ; cz++) {
            for (int cx = minCX; cx <= maxCX; cx++) {
               for (SchematicPlacementManager.PlacementPart part : manager.getPlacementPartsInChunk(cx, cz)) {
                  IntBoundingBox box = part.bb;
                  if (x >= box.minX - range
                     && x <= box.maxX + range
                     && y >= box.minY - range
                     && y <= box.maxY + range
                     && z >= box.minZ - range
                     && z <= box.maxZ + range) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   protected static boolean easyPlaceIsPositionCached(BlockPos pos) {
      long currentTime = System.nanoTime();
      boolean cached = false;

      for (int i = 0; i < EASY_PLACE_POSITIONS.size(); i++) {
         EasyPlaceUtils.PositionCache val = EASY_PLACE_POSITIONS.get(i);
         boolean expired = val.hasExpired(currentTime);
         if (expired) {
            EASY_PLACE_POSITIONS.remove(i);
            i--;
         } else if (val.getPos().equals(pos)) {
            cached = true;
            if (EASY_PLACE_POSITIONS.size() < 16) {
               break;
            }
         }
      }

      return cached;
   }

   protected static void cacheEasyPlacePosition(BlockPos pos) {
      EASY_PLACE_POSITIONS.add(new EasyPlaceUtils.PositionCache(pos, System.nanoTime(), 2000000000L));
   }

   protected static boolean easyPlaceIsTooFast() {
      return System.nanoTime() - easyPlaceLastPickBlockTime < 1000000L * Configs.Generic.EASY_PLACE_SWAP_INTERVAL.getIntegerValue();
   }

   protected static void setEasyPlaceLastPickBlockTime() {
      easyPlaceLastPickBlockTime = System.nanoTime();
   }

   protected static class PositionCache {
      private final BlockPos pos;
      private final long time;
      private final long timeout;

      private PositionCache(BlockPos pos, long time, long timeout) {
         this.pos = pos;
         this.time = time;
         this.timeout = timeout;
      }

      public BlockPos getPos() {
         return this.pos;
      }

      public boolean hasExpired(long currentTime) {
         return currentTime - this.time > this.timeout;
      }
   }
}
