package com.concorddeco.init;

import com.concorddeco.block.AnimatedBlockItem;
import com.concorddeco.block.DecoBlockItem;
import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.platform.Reg;
import com.concorddeco.shape.DecoShape;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public final class DecoBlock implements ItemLike, Supplier<Block> {
   public static final float BLASTPROOF_RESISTANCE = 3600000.0F;
   private static final List<DecoBlock> ALL = new ArrayList<>();
   private static final Map<Block, DecoBlock> BY_BLOCK = new IdentityHashMap<>();
   private final String name;
   private final Category category;
   private final List<DecoBlock.Part> parts;
   private final int containerRows;
   private final RenderLayer renderLayer;
   @Nullable
   private final DecoBlock.Animation animation;
   private final boolean generateBlockState;
   private final boolean generateItemModel;
   private final boolean geoItem;
   @Nullable
   private final HandheldDecoItem.Kind handheld;
   private final DecoBlock.Loot loot;
   private final boolean barrier;
   private final boolean blastproof;
   private final boolean scattered;
   private final boolean stackable;
   private final int headroom;
   @Nullable
   private final String buildingTextures;
   private final Set<TagKey<Block>> tags;
   private final Reg<Block> block;
   private final Reg<Item> item;
   private final DecoBlock.EntityFactory entityFactory;
   @Nullable
   private final Reg<BlockEntityType<AnimatedBlockEntity>> animatedType;
   @Nullable
   private volatile DecoShape shape;

   private DecoBlock(DecoBlock.Builder builder, DecoBlock.Factory factory) {
      this.name = builder.name;
      this.category = builder.category;
      this.parts = List.copyOf(builder.parts);
      this.containerRows = builder.containerRows;
      this.renderLayer = builder.renderLayer;
      this.animation = builder.animation;
      this.generateBlockState = builder.generateBlockState;
      this.generateItemModel = builder.generateItemModel;
      this.geoItem = builder.geoItem;
      this.handheld = builder.handheld;
      this.loot = builder.loot;
      this.barrier = builder.barrier;
      this.blastproof = builder.blastproof;
      this.scattered = builder.scattered;
      this.stackable = builder.stackable;
      this.headroom = builder.headroom;
      this.buildingTextures = builder.buildingTextures;
      this.tags = Collections.unmodifiableSet(builder.tags);
      this.entityFactory = builder.entityFactory;
      Properties properties = builder.properties();
      this.block = ModRegistries.BLOCKS.register(this.name, () -> {
         Block created = factory.create(properties, this);
         BY_BLOCK.put(created, this);
         return created;
      });
      this.item = ModRegistries.ITEMS
         .register(
            this.name,
            () -> this.geoItem
               ? new AnimatedBlockItem(this.block.get(), new net.minecraft.world.item.Item.Properties(), this)
               : (
                  this.handheld != null
                     ? new HandheldDecoItem(this.block.get(), new net.minecraft.world.item.Item.Properties(), this, this.handheld)
                     : new DecoBlockItem(this.block.get(), new net.minecraft.world.item.Item.Properties(), this)
               )
         );
      this.animatedType = this.animation == null
         ? null
         : ModRegistries.BLOCK_ENTITIES
            .register(
               this.animation.blockEntityId(),
               () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(this::newAnimatedEntity, new Block[]{this.block.get()}).build(null)
            );
   }

   public static DecoBlock.Builder builder(Category category, String name) {
      return new DecoBlock.Builder(category, name);
   }

   public static List<DecoBlock> all() {
      return Collections.unmodifiableList(ALL);
   }

   @Nullable
   public static DecoBlock of(Block block) {
      return BY_BLOCK.get(block);
   }

   @Nullable
   public static DecoBlock of(ItemLike item) {
      return item.asItem() instanceof BlockItem blockItem ? of(blockItem.getBlock()) : null;
   }

   public String name() {
      return this.name;
   }

   public Category category() {
      return this.category;
   }

   public String path() {
      return this.category.folder() + "/" + this.name;
   }

   public DecoShape shape() {
      DecoShape result = this.shape;
      if (result == null) {
         synchronized (this) {
            result = this.shape;
            if (result == null) {
               result = this.computeShape();
               this.shape = result;
            }
         }
      }

      return result;
   }

   private DecoShape computeShape() {
      return this.shape(0.0F);
   }

   public DecoShape shape(float yaw) {
      if (this.isAnimated()) {
         return DecoShape.of(List.of(new DecoShape.Part("block/" + this.path(), true, Vec3i.ZERO, 0)), yaw);
      } else {
         return !this.parts.isEmpty()
            ? DecoShape.of(
               this.parts
                  .stream()
                  .map(part -> new DecoShape.Part("block/" + this.category.folder() + "/" + part.model(), false, part.cell(), part.quarterTurns()))
                  .toList(),
               yaw
            )
            : DecoShape.of(List.of(new DecoShape.Part("block/" + this.path(), false, Vec3i.ZERO, 0)), yaw);
      }
   }

   public List<DecoBlock.Part> parts() {
      return this.parts;
   }

   public boolean isContainer() {
      return this.containerRows > 0;
   }

   public int containerRows() {
      return this.containerRows;
   }

   public int containerSize() {
      return this.containerRows * 9;
   }

   public String tooltipKey() {
      return "block.concord_deco." + this.name + ".tooltip";
   }

   public String containerNameKey() {
      return "container.concord_deco." + this.name;
   }

   public RenderLayer renderLayer() {
      return this.renderLayer;
   }

   @Nullable
   public DecoBlock.Animation animation() {
      return this.animation;
   }

   public boolean isAnimated() {
      return this.animation != null;
   }

   public AnimatedBlockEntity newAnimatedEntity(BlockPos pos, BlockState state) {
      return this.entityFactory.create(this, pos, state);
   }

   public BlockEntityType<AnimatedBlockEntity> animatedType() {
      if (this.animatedType == null) {
         throw new IllegalStateException(this.name + " is not an animated block");
      } else {
         return this.animatedType.get();
      }
   }

   public boolean generateBlockState() {
      return this.generateBlockState;
   }

   public boolean generateItemModel() {
      return this.generateItemModel;
   }

   public boolean hasGeoItem() {
      return this.geoItem;
   }

   public DecoBlock.Loot loot() {
      return this.loot;
   }

   public boolean isBlastproof() {
      return this.blastproof;
   }

   public boolean isBarrier() {
      return this.barrier;
   }

   public boolean isScattered() {
      return this.scattered;
   }

   public boolean isStackable() {
      return this.stackable;
   }

   public int headroom() {
      return this.headroom;
   }

   @Nullable
   public String buildingTextures() {
      return this.buildingTextures;
   }

   public Set<TagKey<Block>> tags() {
      return this.tags;
   }

   public Block get() {
      return this.block.get();
   }

   public Item asItem() {
      return this.item.get();
   }

   public record Animation(DecoBlock.GeoRender render, @Nullable String idleAnimation, String blockEntityId) {
   }

   public static final class Builder {
      private final Category category;
      private final String name;
      private Material material = Material.WOOD;
      @Nullable
      private MapColor mapColor;
      @Nullable
      private SoundType sound;
      private float hardness = 1.0F;
      private float resistance = 1.0F;
      private boolean blastproof;
      private boolean noOcclusion;
      @Nullable
      private ToIntFunction<BlockState> light;
      private final List<DecoBlock.Part> parts = new ArrayList<>();
      private int containerRows;
      private RenderLayer renderLayer = RenderLayer.SOLID;
      @Nullable
      private DecoBlock.Animation animation;
      private boolean generateBlockState = true;
      private boolean generateItemModel = true;
      private boolean geoItem;
      @Nullable
      private HandheldDecoItem.Kind handheld;
      private DecoBlock.Loot loot = DecoBlock.Loot.SELF;
      private boolean barrier;
      private boolean scattered;
      private boolean stackable;
      private int headroom;
      @Nullable
      private String buildingTextures;
      private final Set<TagKey<Block>> tags = new LinkedHashSet<>();
      private DecoBlock.EntityFactory entityFactory = AnimatedBlockEntity::new;

      private Builder(Category category, String name) {
         this.category = category;
         this.name = name;
      }

      public DecoBlock.Builder material(Material material) {
         this.material = material;
         return this;
      }

      public DecoBlock.Builder mapColor(MapColor mapColor) {
         this.mapColor = mapColor;
         return this;
      }

      public DecoBlock.Builder sound(SoundType sound) {
         this.sound = sound;
         return this;
      }

      public DecoBlock.Builder strength(float hardness, float resistance) {
         this.hardness = hardness;
         this.resistance = resistance;
         return this;
      }

      public DecoBlock.Builder noOcclusion() {
         this.noOcclusion = true;
         return this;
      }

      public DecoBlock.Builder light(ToIntFunction<BlockState> light) {
         this.light = light;
         return this;
      }

      public DecoBlock.Builder part(String model, int x, int y, int z, int quarterTurns) {
         this.parts.add(new DecoBlock.Part(model, new Vec3i(x, y, z), quarterTurns));
         return this;
      }

      public DecoBlock.Builder container(int rows) {
         if (rows >= 1 && rows <= 6) {
            this.containerRows = rows;
            return this;
         } else {
            throw new IllegalArgumentException(this.name + ": a chest menu has 1 to 6 rows, not " + rows);
         }
      }

      public DecoBlock.Builder cutout() {
         this.renderLayer = RenderLayer.CUTOUT;
         return this;
      }

      public DecoBlock.Builder translucent() {
         this.renderLayer = RenderLayer.TRANSLUCENT;
         return this;
      }

      public DecoBlock.Builder renderLayer(RenderLayer renderLayer) {
         this.renderLayer = renderLayer;
         return this;
      }

      public DecoBlock.Builder animated(DecoBlock.GeoRender render) {
         return this.animated(render, null);
      }

      public DecoBlock.Builder animated(DecoBlock.GeoRender render, @Nullable String idleAnimation) {
         this.animation = new DecoBlock.Animation(render, idleAnimation, this.name);
         return this;
      }

      public DecoBlock.Builder blockEntityId(String id) {
         if (this.animation == null) {
            throw new IllegalStateException(this.name + ": call animated(...) before blockEntityId(...)");
         }

         this.animation = new DecoBlock.Animation(this.animation.render(), this.animation.idleAnimation(), id);
         return this;
      }

      public DecoBlock.Builder entity(DecoBlock.EntityFactory factory) {
         if (this.animation == null) {
            throw new IllegalStateException(this.name + ": call animated(...) before entity(...)");
         }

         this.entityFactory = factory;
         return this;
      }

      public DecoBlock.Builder customBlockState() {
         this.generateBlockState = false;
         return this;
      }

      public DecoBlock.Builder customItemModel() {
         this.generateItemModel = false;
         return this;
      }

      public DecoBlock.Builder geoItem() {
         if (this.animation == null) {
            throw new IllegalStateException(this.name + ": call animated(...) before geoItem()");
         }

         this.geoItem = true;
         this.generateItemModel = false;
         return this;
      }

      public DecoBlock.Builder handheld(HandheldDecoItem.Kind kind) {
         this.handheld = kind;
         return this;
      }

      public DecoBlock.Builder barrier() {
         this.barrier = true;
         return this;
      }

      public DecoBlock.Builder blastproof() {
         this.blastproof = true;
         this.tags.add(BlockTags.WITHER_IMMUNE);
         return this;
      }

      public DecoBlock.Builder scatter() {
         this.scattered = true;
         return this;
      }

      public DecoBlock.Builder stackable() {
         this.stackable = true;
         return this;
      }

      public DecoBlock.Builder headroom(int blocks) {
         this.headroom = blocks;
         return this;
      }

      public DecoBlock.Builder buildingTextures(String textures) {
         this.buildingTextures = textures;
         return this;
      }

      public DecoBlock.Builder loot(DecoBlock.Loot loot) {
         this.loot = loot;
         return this;
      }

      public DecoBlock.Builder tag(TagKey<Block> tag) {
         this.tags.add(tag);
         return this;
      }

      public DecoBlock build(DecoBlock.Factory factory) {
         if (this.animation != null && this.containerRows > 0) {
            throw new IllegalStateException(this.name + ": an animated block cannot also be a container");
         }

         if (this.animation == null || !this.scattered && !this.stackable) {
            if (this.material.tool() != null) {
               this.tags.add(this.material.tool());
            }

            DecoBlock block = new DecoBlock(this, factory);
            DecoBlock.ALL.add(block);
            return block;
         } else {
            throw new IllegalStateException(this.name + ": an animated block cannot be scattered or stacked");
         }
      }

      private Properties properties() {
         Properties properties = Properties.of()
            .mapColor(this.mapColor == null ? this.material.mapColor() : this.mapColor)
            .sound(this.sound == null ? this.material.sound() : this.sound)
            .strength(this.hardness, this.blastproof ? 3600000.0F : this.resistance);
         if (this.light != null) {
            properties.lightLevel(this.light);
         }

         return this.noOcclusion ? properties.noOcclusion() : properties;
      }
   }

   @FunctionalInterface
   public interface EntityFactory {
      AnimatedBlockEntity create(DecoBlock var1, BlockPos var2, BlockState var3);
   }

   @FunctionalInterface
   public interface Factory {
      Block create(Properties var1, DecoBlock var2);
   }

   public enum GeoRender {
      CUTOUT,
      CUTOUT_NO_CULL,
      TRANSLUCENT,
      TRANSLUCENT_CULL;
   }

   public enum Loot {
      SELF,
      CUSTOM;
   }

   public record Part(String model, Vec3i cell, int quarterTurns) {
   }
}
