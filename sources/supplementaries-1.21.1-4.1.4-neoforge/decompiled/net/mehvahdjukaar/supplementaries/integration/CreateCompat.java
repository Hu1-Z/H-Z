package net.mehvahdjukaar.supplementaries.integration;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.integration.create.BambooSpikesBehavior;
import net.mehvahdjukaar.supplementaries.integration.create.BlackboardDisplayTarget;
import net.mehvahdjukaar.supplementaries.integration.create.ClockDisplaySource;
import net.mehvahdjukaar.supplementaries.integration.create.FlintBlockBehavior;
import net.mehvahdjukaar.supplementaries.integration.create.FluidFillLevelDisplaySource;
import net.mehvahdjukaar.supplementaries.integration.create.GlobeDisplaySource;
import net.mehvahdjukaar.supplementaries.integration.create.HourglassBehavior;
import net.mehvahdjukaar.supplementaries.integration.create.ItemDisplayDisplaySource;
import net.mehvahdjukaar.supplementaries.integration.create.NoticeBoardDisplaySource;
import net.mehvahdjukaar.supplementaries.integration.create.NoticeBoardDisplayTarget;
import net.mehvahdjukaar.supplementaries.integration.create.PresentRecipientAttribute;
import net.mehvahdjukaar.supplementaries.integration.create.SchematicRequirements;
import net.mehvahdjukaar.supplementaries.integration.create.SpeakerBlockDisplayTarget;
import net.mehvahdjukaar.supplementaries.integration.create.TextHolderDisplayTarget;
import net.mehvahdjukaar.supplementaries.integration.create.WindVaneDisplaySource;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CreateCompat {
   public static final Supplier<ItemAttributeType> PRESENT_ATTRIBUTE = RegHelper.register(
      Supplementaries.res("present_recipient"), PresentRecipientAttribute.Type::new, CreateRegistries.ITEM_ATTRIBUTE_TYPE
   );

   public static void setup() {
      registerCannonBehaviours(ModRegistry.CANNON.get());
      registerExtraMovementBehaviours();
      SchematicRequirements.register();
   }

   public static void init() {
   }

   public static void setupClient() {
   }

   public static void registerExtraMovementBehaviours() {
      try {
         MovementBehaviour.REGISTRY.register(ModRegistry.BAMBOO_SPIKES.get(), new BambooSpikesBehavior());
         MovementBehaviour.REGISTRY.register(ModRegistry.HOURGLASS.get(), new HourglassBehavior());
         MovementBehaviour.REGISTRY.register(ModRegistry.FLINT_BLOCK.get(), new FlintBlockBehavior());
      } catch (Exception e) {
         Supplementaries.LOGGER.warn("failed to register supplementaries create behaviors: {}", String.valueOf(e));
      }
   }

   public static boolean onContraptionInteractClient(@Nullable BlockEntity be, Entity contraption, BlockPos localPos, boolean secondaryUse) {
      if (secondaryUse && be instanceof CannonBlockTile cannon) {
         CreateClientCompat.startControlling(cannon, contraption, localPos);
         return true;
      } else {
         return false;
      }
   }

   public static boolean isContraption(MovementContext context, Entity passenger) {
      return false;
   }

   public static Rotation isClockWise(UnaryOperator<Vec3> rot, Direction dir) {
      Vec3 v = MthUtils.V3itoV3(dir.getNormal());
      Vec3 v2 = rot.apply(v);
      double dot = v2.dot(new Vec3(0.0, 1.0, 0.0));
      if (dot > 0.0) {
         return Rotation.CLOCKWISE_90;
      } else {
         return dot < 0.0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.NONE;
      }
   }

   public static ItemStack getDisplayedItem(DisplayLinkContext context, BlockEntity source, Predicate<ItemStack> predicate) {
      if (source instanceof ItemDisplayTile display) {
         ItemStack stack = display.getDisplayedItem();
         if (predicate.test(stack)) {
            return stack;
         }
      } else {
         for (int i = 0; i < 32; i++) {
            BlockPos pos = context.getSourcePos();
            TransportedItemStackHandlerBehaviour behaviour = (TransportedItemStackHandlerBehaviour)BlockEntityBehaviour.get(
               context.level(), pos, TransportedItemStackHandlerBehaviour.TYPE
            );
            if (behaviour == null) {
               break;
            }

            MutableObject<ItemStack> stackHolder = new MutableObject();
            behaviour.handleCenteredProcessingOnAllItems(0.25F, tis -> {
               stackHolder.setValue(tis.stack);
               return TransportedResult.doNothing();
            });
            ItemStack stack = (ItemStack)stackHolder.getValue();
            if (stack != null && predicate.test(stack)) {
               return stack;
            }
         }
      }

      return ItemStack.EMPTY;
   }

   public static void changeState(MovementContext context, BlockState newState) {
      Map<BlockPos, StructureBlockInfo> blocks = context.contraption.getBlocks();
      if (blocks.containsKey(context.localPos)) {
         context.state = newState;
         StructureBlockInfo info = blocks.get(context.localPos);
         StructureBlockInfo newInfo = new StructureBlockInfo(info.pos(), newState, info.nbt());
         blocks.replace(context.localPos, newInfo);
      }
   }

   public static void registerCannonBehaviours(Block cannon) {
      MovingInteractionBehaviour.REGISTRY.register(cannon, new MovingInteractionBehaviour() {
         public boolean handlePlayerInteraction(Player player, InteractionHand activeHand, BlockPos localPos, AbstractContraptionEntity contraptionEntity) {
            if (contraptionEntity.level().isClientSide) {
               BlockEntity be = contraptionEntity.getContraption().getBlockEntityClientSide(localPos);
               return CreateCompat.onContraptionInteractClient(be, contraptionEntity, localPos, player.isSecondaryUseActive());
            } else {
               return player.isSecondaryUseActive();
            }
         }
      });
   }

   public static boolean isContraptionEntity(Entity entity) {
      return entity instanceof AbstractContraptionEntity;
   }

   public static Vec3 contraptionPosToGlobalPos(Entity contraption, Vec3 localVec, float partialTicks) {
      return ((AbstractContraptionEntity)contraption).toGlobalVector(localVec, partialTicks);
   }

   public static Quaternionf getContraptionRotation(Entity contraption, float partialTicks) {
      AbstractContraptionEntity c = (AbstractContraptionEntity)contraption;
      Vec3 x = c.applyRotation(new Vec3(1.0, 0.0, 0.0), partialTicks);
      Vec3 y = c.applyRotation(new Vec3(0.0, 1.0, 0.0), partialTicks);
      Vec3 z = c.applyRotation(new Vec3(0.0, 0.0, 1.0), partialTicks);
      Matrix3f rot = new Matrix3f(
         new Vector3f((float)x.x, (float)x.y, (float)x.z), new Vector3f((float)y.x, (float)y.y, (float)y.z), new Vector3f((float)z.x, (float)z.y, (float)z.z)
      );
      return new Quaternionf().setFromNormalized(rot);
   }

   public static Vec3 getContactPointMotion(Entity contraption, Vec3 worldPoint) {
      return ((AbstractContraptionEntity)contraption).getContactPointMotion(worldPoint);
   }

   @Nullable
   public static BlockEntity getClientBlockEntity(Entity contraption, BlockPos localPos) {
      return ((AbstractContraptionEntity)contraption).getContraption().getBlockEntityClientSide(localPos);
   }

   @Nullable
   public static Entity findContraption(Level level, UUID contraptionId) {
      if (level instanceof ServerLevel sl) {
         return sl.getEntity(contraptionId) instanceof AbstractContraptionEntity ce && !ce.isRemoved() ? ce : null;
      } else {
         if (level instanceof ClientLevel cl) {
            for (Entity e : cl.entitiesForRendering()) {
               if (e instanceof AbstractContraptionEntity ce && !ce.isRemoved() && ce.getUUID().equals(contraptionId)) {
                  return e;
               }
            }
         }

         return null;
      }
   }

   public static void persistCannonAim(Entity contraption, BlockPos localPos, Quaternionf localRot, byte firePower) {
      Contraption c = ((AbstractContraptionEntity)contraption).getContraption();
      StructureBlockInfo info = (StructureBlockInfo)c.getBlocks().get(localPos);
      if (info != null) {
         CompoundTag nbt = info.nbt() != null ? info.nbt().copy() : new CompoundTag();
         CannonBlockTile.saveAimInNBT(nbt, info.state(), localRot, firePower);
         c.getBlocks().put(localPos, new StructureBlockInfo(info.pos(), info.state(), nbt));
      }
   }

   public static void addDisplaySourceModeConfig(
      ModularGuiLineBuilder builder, int width, String configKey, String titleKey, String optionPrefix, String... options
   ) {
      List<MutableComponent> opts = new ArrayList<>();

      for (String o : options) {
         opts.add(Component.translatable("create." + optionPrefix + "." + o));
      }

      MutableComponent title = Component.translatable("create." + titleKey);
      builder.addSelectionScrollInput(0, width, (si, l) -> si.forOptions(opts).titled(title), configKey);
   }

   static {
      RegHelper.register(Supplementaries.res("notice_board_display_target"), () -> {
         NoticeBoardDisplayTarget obj = new NoticeBoardDisplayTarget();
         DisplayTarget.BY_BLOCK_ENTITY.register(ModRegistry.NOTICE_BOARD_TILE.get(), obj);
         return obj;
      }, CreateRegistries.DISPLAY_TARGET);
      RegHelper.register(Supplementaries.res("text_holder_display_target"), () -> {
         TextHolderDisplayTarget obj = new TextHolderDisplayTarget();
         DisplayTarget.BY_BLOCK_ENTITY.register(ModRegistry.WAY_SIGN_TILE.get(), obj);
         DisplayTarget.BY_BLOCK_ENTITY.register(ModRegistry.DOORMAT_TILE.get(), obj);
         return obj;
      }, CreateRegistries.DISPLAY_TARGET);
      RegHelper.register(Supplementaries.res("speaker_block_display_target"), () -> {
         SpeakerBlockDisplayTarget obj = new SpeakerBlockDisplayTarget();
         DisplayTarget.BY_BLOCK_ENTITY.register(ModRegistry.SPEAKER_BLOCK_TILE.get(), obj);
         return obj;
      }, CreateRegistries.DISPLAY_TARGET);
      RegHelper.register(Supplementaries.res("blackboard_display_target"), () -> {
         BlackboardDisplayTarget obj = new BlackboardDisplayTarget();
         DisplayTarget.BY_BLOCK_ENTITY.register(ModRegistry.BLACKBOARD_TILE.get(), obj);
         return obj;
      }, CreateRegistries.DISPLAY_TARGET);
      RegHelper.register(Supplementaries.res("globe_display_source"), () -> {
         GlobeDisplaySource obj = new GlobeDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.GLOBE_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
      RegHelper.register(Supplementaries.res("notice_board_display_source"), () -> {
         NoticeBoardDisplaySource obj = new NoticeBoardDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.NOTICE_BOARD_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
      RegHelper.register(Supplementaries.res("clock_source"), () -> {
         ClockDisplaySource obj = new ClockDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.CLOCK_BLOCK_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
      RegHelper.register(Supplementaries.res("wind_vane_source"), () -> {
         WindVaneDisplaySource obj = new WindVaneDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.WIND_VANE_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
      RegHelper.register(Supplementaries.res("item_display_source"), () -> {
         ItemDisplayDisplaySource obj = new ItemDisplayDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.PEDESTAL_TILE.get(), List.of(obj));
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.ITEM_SHELF_TILE.get(), List.of(obj));
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.STATUE_TILE.get(), List.of(obj));
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.HOURGLASS_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
      RegHelper.register(Supplementaries.res("fluid_tank_source"), () -> {
         FluidFillLevelDisplaySource obj = new FluidFillLevelDisplaySource();
         DisplaySource.BY_BLOCK_ENTITY.register(ModRegistry.JAR_TILE.get(), List.of(obj));
         return obj;
      }, CreateRegistries.DISPLAY_SOURCE);
   }
}
