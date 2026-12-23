package team.creative.creativecore.common.util.filter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.ArrayUtils;
import team.creative.creativecore.common.util.CompoundSerializer;
import team.creative.creativecore.common.util.registry.exception.RegistryException;
import team.creative.creativecore.common.util.type.list.SingletonList;

public abstract class BlockFilter implements Filter<Block>, CompoundSerializer {
   public static final FilterRegistry<BlockFilter> REGISTRY = new FilterRegistry<>();
   public static final BlockFilter ANY = new BlockFilter() {
      public boolean is(Block t) {
         return true;
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         return provider.lookupOrThrow(Registries.BLOCK).listElements().<Block>map(Reference::value).toList();
      }
   };
   public static final BlockFilter.BlockFilterProperty AXIS = new BlockFilter.BlockFilterProperty(BlockStateProperties.AXIS);
   public static final BlockFilter.BlockFilterProperty FACING = new BlockFilter.BlockFilterProperty(BlockStateProperties.FACING);

   public static BlockFilter block(Block block) {
      return new BlockFilter.BlockFilterBlock(block);
   }

   public static BlockFilter blocks(Block... blocks) {
      return new BlockFilter.BlockFilterBlocks(blocks);
   }

   public static BlockFilter instance(Class<? extends Block> clazz) {
      return new BlockFilter.BlockFilterClass(clazz);
   }

   public static BlockFilter tag(TagKey<Block> tag) {
      return new BlockFilter.BlockFilterTag(tag);
   }

   public abstract Collection<Block> getPossibleBlocks(Provider var1);

   @Override
   public CompoundTag write() {
      CompoundTag nbt = new CompoundTag();
      this.writeInternal(nbt);

      try {
         nbt.putString("t", REGISTRY.getId(this));
         return nbt;
      } catch (RegistryException e) {
         throw new RuntimeException(e);
      }
   }

   protected abstract void writeInternal(CompoundTag var1);

   static {
      REGISTRY.register("b", BlockFilter.BlockFilterBlock.class, BlockFilter.BlockFilterBlock::new);
      REGISTRY.register("s", BlockFilter.BlockFilterBlocks.class, BlockFilter.BlockFilterBlocks::new);
      REGISTRY.register("c", BlockFilter.BlockFilterClass.class, BlockFilter.BlockFilterClass::new);
      REGISTRY.register("ta", BlockFilter.BlockFilterTag.class, BlockFilter.BlockFilterTag::new);
      REGISTRY.registerStatic("any", BlockFilter.class, ANY);
      REGISTRY.registerStatic("a", BlockFilter.BlockFilterProperty.class, AXIS);
      REGISTRY.registerStatic("f", BlockFilter.BlockFilterProperty.class, FACING);
   }

   private static class BlockFilterBlock extends BlockFilter {
      public final Block block;

      public BlockFilterBlock(Block block) {
         this.block = block;
      }

      public BlockFilterBlock(CompoundTag nbt) {
         this.block = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(nbt.getString("b")));
      }

      public boolean is(Block t) {
         return t == this.block;
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
         nbt.putString("b", BuiltInRegistries.BLOCK.getKey(this.block).toString());
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         return new SingletonList<>(this.block);
      }
   }

   private static class BlockFilterBlocks extends BlockFilter {
      public final Block[] blocks;

      public BlockFilterBlocks(Block... blocks) {
         this.blocks = blocks;
      }

      public BlockFilterBlocks(CompoundTag nbt) {
         ListTag list = nbt.getList("b", 8);
         this.blocks = new Block[list.size()];

         for (int i = 0; i < this.blocks.length; i++) {
            this.blocks[i] = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(list.getString(i)));
         }
      }

      public boolean is(Block t) {
         return ArrayUtils.contains(this.blocks, t);
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
         ListTag list = new ListTag();

         for (int i = 0; i < this.blocks.length; i++) {
            list.add(StringTag.valueOf(BuiltInRegistries.BLOCK.getKey(this.blocks[i]).toString()));
         }

         nbt.put("b", list);
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         return Arrays.asList(this.blocks);
      }
   }

   private static class BlockFilterClass extends BlockFilter {
      public final Class<? extends Block> clazz;

      public BlockFilterClass(Class<? extends Block> clazz) {
         this.clazz = clazz;
      }

      public BlockFilterClass(CompoundTag nbt) {
         Class temp = null;

         try {
            temp = Class.forName(nbt.getString("c"));
         } catch (Exception var4) {
         }

         this.clazz = temp;
      }

      public boolean is(Block t) {
         return this.clazz != null && this.clazz.isInstance(t);
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
         nbt.putString("c", this.clazz.getName());
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         return provider.lookupOrThrow(Registries.BLOCK).listElements().filter(x -> this.is((Block)x.value())).<Block>map(Reference::value).toList();
      }
   }

   public static class BlockFilterProperty extends BlockFilter {
      public final Property<?> property;

      public BlockFilterProperty(Property<?> property) {
         this.property = property;
      }

      public boolean is(Block t) {
         return t.defaultBlockState().hasProperty(this.property);
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         return provider.lookupOrThrow(Registries.BLOCK).listElements().filter(x -> this.is((Block)x.value())).<Block>map(Reference::value).toList();
      }
   }

   private static class BlockFilterTag extends BlockFilter {
      public final TagKey<Block> tag;

      public BlockFilterTag(TagKey<Block> tag) {
         this.tag = tag;
      }

      public BlockFilterTag(CompoundTag nbt) {
         this.tag = TagKey.create(Registries.BLOCK, ResourceLocation.parse(nbt.getString("t")));
      }

      @Override
      protected void writeInternal(CompoundTag nbt) {
         nbt.putString("t", this.tag.location().toString());
      }

      public boolean is(Block t) {
         return t.builtInRegistryHolder().is(this.tag);
      }

      @Override
      public Collection<Block> getPossibleBlocks(Provider provider) {
         Optional<Named<Block>> o = provider.lookupOrThrow(this.tag.registry()).get(this.tag);
         if (!o.isPresent()) {
            return Collections.EMPTY_LIST;
         }

         List<Block> list = new ArrayList<>();

         for (Holder<Block> holder : o.get()) {
            list.add((Block)holder.value());
         }

         return list;
      }
   }
}
