package com.sk89q.worldedit.neoforge;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.sk89q.worldedit.blocks.BaseItemStack;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.internal.block.BlockStateIdAccess;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.neoforge.internal.NBTConverter;
import com.sk89q.worldedit.neoforge.internal.NeoForgeTransmogrifier;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.biome.BiomeType;
import com.sk89q.worldedit.world.biome.BiomeTypes;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.sk89q.worldedit.world.item.ItemType;
import com.sk89q.worldedit.world.item.ItemTypes;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.enginehub.linbus.tree.LinCompoundTag;

public final class NeoForgeAdapter {
   private static final Codec<DataComponentPatch> COMPONENTS_CODEC = DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).codec();

   private NeoForgeAdapter() {
   }

   public static World adapt(ServerLevel world) {
      return new NeoForgeWorld(world);
   }

   public static ServerLevel adapt(World world) {
      Preconditions.checkNotNull(world);
      if (world instanceof NeoForgeWorld) {
         return ((NeoForgeWorld)world).getWorld();
      } else {
         throw new UnsupportedOperationException("Cannot adapt from a " + world.getClass());
      }
   }

   public static Biome adapt(BiomeType biomeType) {
      return (Biome)ServerLifecycleHooks.getCurrentServer()
         .registryAccess()
         .registryOrThrow(Registries.BIOME)
         .getOptional(ResourceLocation.parse(biomeType.id()))
         .orElseThrow(() -> new IllegalStateException("No biome for " + biomeType.id()));
   }

   public static BiomeType adapt(Biome biome) {
      ResourceLocation id = ServerLifecycleHooks.getCurrentServer().registryAccess().registryOrThrow(Registries.BIOME).getKey(biome);
      Objects.requireNonNull(id, "biome is not registered");
      return BiomeTypes.get(id.toString());
   }

   public static Vector3 adapt(Vec3 vector) {
      return Vector3.at(vector.x, vector.y, vector.z);
   }

   public static BlockVector3 adapt(BlockPos pos) {
      return BlockVector3.at(pos.getX(), pos.getY(), pos.getZ());
   }

   public static Vec3 toVec3(BlockVector3 vector) {
      return new Vec3(vector.x(), vector.y(), vector.z());
   }

   public static Direction adapt(com.sk89q.worldedit.util.Direction face) {
      switch (face) {
         case NORTH:
            return Direction.NORTH;
         case SOUTH:
            return Direction.SOUTH;
         case WEST:
            return Direction.WEST;
         case EAST:
            return Direction.EAST;
         case DOWN:
            return Direction.DOWN;
         case UP:
         default:
            return Direction.UP;
      }
   }

   public static com.sk89q.worldedit.util.Direction adaptEnumFacing(@Nullable Direction face) {
      if (face == null) {
         return null;
      }

      switch (face) {
         case NORTH:
            return com.sk89q.worldedit.util.Direction.NORTH;
         case SOUTH:
            return com.sk89q.worldedit.util.Direction.SOUTH;
         case WEST:
            return com.sk89q.worldedit.util.Direction.WEST;
         case EAST:
            return com.sk89q.worldedit.util.Direction.EAST;
         case DOWN:
            return com.sk89q.worldedit.util.Direction.DOWN;
         case UP:
         default:
            return com.sk89q.worldedit.util.Direction.UP;
      }
   }

   public static BlockPos toBlockPos(BlockVector3 vector) {
      return new BlockPos(vector.x(), vector.y(), vector.z());
   }

   @Deprecated
   public static com.sk89q.worldedit.registry.state.Property<?> adaptProperty(Property<?> property) {
      return NeoForgeTransmogrifier.transmogToWorldEditProperty(property);
   }

   @Deprecated
   public static Map<com.sk89q.worldedit.registry.state.Property<?>, Object> adaptProperties(BlockType block, Map<Property<?>, Comparable<?>> mcProps) {
      Map<com.sk89q.worldedit.registry.state.Property<?>, Object> props = new TreeMap<>(
         Comparator.comparing(com.sk89q.worldedit.registry.state.Property::getName)
      );

      for (Entry<Property<?>, Comparable<?>> prop : mcProps.entrySet()) {
         Object value = prop.getValue();
         if (prop.getKey() instanceof DirectionProperty) {
            value = adaptEnumFacing((Direction)value);
         } else if (prop.getKey() instanceof EnumProperty) {
            value = ((StringRepresentable)value).getSerializedName();
         }

         props.put(block.getProperty(prop.getKey().getName()), value);
      }

      return props;
   }

   public static BlockState adapt(com.sk89q.worldedit.world.block.BlockState blockState) {
      int blockStateId = BlockStateIdAccess.getBlockStateId(blockState);
      return !BlockStateIdAccess.isValidInternalId(blockStateId) ? NeoForgeTransmogrifier.transmogToMinecraft(blockState) : Block.stateById(blockStateId);
   }

   public static com.sk89q.worldedit.world.block.BlockState adapt(BlockState blockState) {
      int blockStateId = Block.getId(blockState);
      com.sk89q.worldedit.world.block.BlockState worldEdit = BlockStateIdAccess.getBlockStateById(blockStateId);
      return worldEdit == null ? NeoForgeTransmogrifier.transmogToWorldEdit(blockState) : worldEdit;
   }

   public static Block adapt(BlockType blockType) {
      return (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockType.id()));
   }

   public static BlockType adapt(Block block) {
      return BlockTypes.get(BuiltInRegistries.BLOCK.getKey(block).toString());
   }

   public static Item adapt(ItemType itemType) {
      return (Item)BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemType.id()));
   }

   public static ItemType adapt(Item item) {
      return ItemTypes.get(BuiltInRegistries.ITEM.getKey(item).toString());
   }

   public static ItemStack adapt(BaseItemStack baseItemStack) {
      ItemStack itemStack = new ItemStack(adapt(baseItemStack.getType()), baseItemStack.getAmount());
      LinCompoundTag nbt = baseItemStack.getNbt();
      if (nbt != null) {
         DataComponentPatch componentPatch = (DataComponentPatch)COMPONENTS_CODEC.parse(
               ServerLifecycleHooks.getCurrentServer().registryAccess().createSerializationContext(NbtOps.INSTANCE), NBTConverter.toNative(nbt)
            )
            .getOrThrow();
         itemStack.applyComponents(componentPatch);
      }

      return itemStack;
   }

   public static BaseItemStack adapt(ItemStack itemStack) {
      CompoundTag tag = (CompoundTag)COMPONENTS_CODEC.encodeStart(
            ServerLifecycleHooks.getCurrentServer().registryAccess().createSerializationContext(NbtOps.INSTANCE), itemStack.getComponentsPatch()
         )
         .getOrThrow();
      return new BaseItemStack(adapt(itemStack.getItem()), LazyReference.from(() -> NBTConverter.fromNative(tag)), itemStack.getCount());
   }

   public static NeoForgePlayer adaptPlayer(ServerPlayer player) {
      Preconditions.checkNotNull(player);
      return new NeoForgePlayer(player);
   }

   public static Actor adaptCommandSource(CommandSourceStack commandSourceStack) {
      Preconditions.checkNotNull(commandSourceStack);
      if (commandSourceStack.isPlayer()) {
         return adaptPlayer(commandSourceStack.getPlayer());
      } else {
         return NeoForgeWorldEdit.inst.getConfig().commandBlockSupport && commandSourceStack.source instanceof BaseCommandBlock commandBlock
            ? new NeoForgeBlockCommandSender(commandBlock)
            : new NeoForgeCommandSender(commandSourceStack);
      }
   }
}
