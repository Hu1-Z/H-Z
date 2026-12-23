package net.mehvahdjukaar.supplementaries.common.block.tiles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.SpriteCoordinateUnExpander;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookModelVisuals;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookType;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManager;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManagerClient;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EnchantRedesignCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BookPileBlockTile extends ItemDisplayTile implements IExtraModelDataProvider {
   public static final ModelDataKey<BookPileBlockTile.BooksList> BOOKS_KEY = ModBlockProperties.BOOKS_KEY;
   public final boolean horizontal;
   public final BookPileBlockTile.BooksList booksVisuals = new BookPileBlockTile.BooksList();
   private float enchantPower = 0.0F;

   public BookPileBlockTile(BlockPos pos, BlockState state) {
      this(pos, state, false);
   }

   public BookPileBlockTile(BlockPos pos, BlockState state, boolean horizontal) {
      super(ModRegistry.BOOK_PILE_TILE.get(), pos, state, 4);
      this.horizontal = horizontal;
   }

   public void addExtraModelData(Builder builder) {
      builder.with(BOOKS_KEY, this.booksVisuals);
   }

   private ItemStack getBookOrDefault(int index) {
      ItemStack stack = this.getItem(index);
      return stack.isEmpty() ? Items.BOOK.getDefaultInstance() : stack;
   }

   private int countBooks() {
      return (int)this.getItems().stream().filter(i -> !i.isEmpty()).count();
   }

   private void ensureInventoryMatchesBlockState() {
      int expected = (Integer)this.getBlockState().getValue(BookPileBlock.BOOKS);
      if (this.countBooks() < expected) {
         this.consolidateBookPile();

         for (int i = this.countBooks(); i < expected; i++) {
            this.setItem(i, Items.BOOK.getDefaultInstance());
         }

         this.setChanged();
      }
   }

   public void saveAdditional(CompoundTag compound, Provider registries) {
      super.saveAdditional(compound, registries);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (this.level != null && this.level.isClientSide) {
         this.requestModelReload();
      }
   }

   protected void applyImplicitComponents(DataComponentInput componentInput) {
      NonNullList<ItemStack> itemsCopy = null;
      if (componentInput.get(DataComponents.CONTAINER) == null) {
         itemsCopy = this.getItems();
         this.setItems(NonNullList.withSize(4, ItemStack.EMPTY));
      }

      super.applyImplicitComponents(componentInput);
      this.setItems(itemsCopy);
   }

   public void onItemRemoved(Player player, ItemStack stack, int slot) {
      super.onItemRemoved(player, stack, slot);
      int books = this.countBooks();
      if (books == 0) {
         this.level.removeBlock(this.worldPosition, false);
      } else {
         this.consolidateBookPile();
         this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(BookPileBlock.BOOKS, books), 2);
      }
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      super.serverSideUpdateWhenChanged(registries);
      int expected = (Integer)this.getBlockState().getValue(BookPileBlock.BOOKS);
      int actual = this.countBooks();
      if (actual < expected) {
         this.ensureInventoryMatchesBlockState();
      } else if (actual > expected) {
         this.consolidateBookPile();
         this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(BookPileBlock.BOOKS, actual), 2);
      }

      this.enchantPower = 0.0F;

      for (int i = 0; i < 4; i++) {
         ItemStack itemStack = this.getItem(i);
         if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            BookType type = PlaceableBookManager.get(item, this.horizontal, this.level.registryAccess());
            if (type != null) {
               this.enchantPower = this.enchantPower + type.enchantPower();
            }
         }
      }
   }

   private void consolidateBookPile() {
      NonNullList<ItemStack> items = this.getItems();
      int target = 0;

      for (int i = 0; i < items.size(); i++) {
         ItemStack stack = (ItemStack)items.get(i);
         if (!stack.isEmpty()) {
            if (i != target) {
               items.set(target, stack);
               items.set(i, ItemStack.EMPTY);
            }

            target++;
         }
      }
   }

   public void clientSideUpdateWhenChanged(Provider registries) {
      super.clientSideUpdateWhenChanged(registries);
      this.booksVisuals.clear();
      int expected = (Integer)this.getBlockState().getValue(BookPileBlock.BOOKS);

      for (int index = 0; index < expected; index++) {
         ItemStack stack = this.getBookOrDefault(index);
         BookModelVisuals last = index == 0 ? null : this.booksVisuals.get(index - 1).type;
         this.booksVisuals
            .add(index, new BookPileBlockTile.BookVisualData(stack, this.worldPosition, index, this.horizontal, this.level.registryAccess(), last));
      }
   }

   public float getEnchantPower() {
      return this.enchantPower;
   }

   public boolean canTakeItem(Container container, int i, ItemStack itemStack) {
      return false;
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return false;
   }

   public boolean canOpen(Player player) {
      return false;
   }

   public static class BookVisualData {
      private final float yAngle;
      private final BookModelVisuals type;
      private final ItemStack stack;

      public BookVisualData(ItemStack bookStack, BlockPos pos, int index, boolean isHorizontal, Provider provider, @Nullable BookModelVisuals lastColor) {
         this.stack = bookStack;
         Random rand = new Random(pos.below(2).asLong());

         for (int j = 0; j < index; j++) {
            rand.nextInt();
         }

         this.yAngle = (float)(rand.nextInt(32) * Math.PI / 16.0);
         List<BookModelVisuals> possibleTypes = PlaceableBookManagerClient.getValidModelsForBookItem(provider, this.stack, isHorizontal);
         List<BookModelVisuals> looksGood = new ArrayList<>();

         for (BookModelVisuals type : possibleTypes) {
            if ((lastColor == null || type.looksGoodNextTo(lastColor)) && type != lastColor) {
               looksGood.add(type);
            }
         }

         if (looksGood.isEmpty()) {
            looksGood = possibleTypes;
         }

         this.type = looksGood.get(rand.nextInt(looksGood.size()));
      }

      public VertexConsumer getBuilder(MultiBufferSource buffer) {
         if (this.type.hasGlint() && ClientConfigs.Tweaks.BOOK_GLINT.get()) {
            VertexConsumer foilBuilder = null;
            if (CompatHandler.ENCHANTEDBOOKREDESIGN) {
               foilBuilder = EnchantRedesignCompat.getBookColoredFoil(this.stack, buffer);
            }

            if (foilBuilder == null) {
               foilBuilder = new SpriteCoordinateUnExpander(buffer.getBuffer(RenderType.entityGlint()), ModMaterials.BOOK_GLINT_MATERIAL.sprite());
            }

            return foilBuilder;
         } else {
            return null;
         }
      }

      public float getAngle() {
         return this.yAngle;
      }

      public ModelResourceLocation getModel() {
         return this.type.model();
      }
   }

   public record BooksList(List<BookPileBlockTile.BookVisualData> books) {
      public BooksList() {
         this(new ArrayList<>());
      }

      private void add(BookPileBlockTile.BookVisualData visualBook) {
         this.books.add(visualBook);
      }

      private void add(int i, BookPileBlockTile.BookVisualData visualBook) {
         this.books.add(i, visualBook);
      }

      private void clear() {
         this.books.clear();
      }

      public boolean isEmpty() {
         return this.books.isEmpty();
      }

      public BookPileBlockTile.BookVisualData get(int i) {
         return this.books.get(i);
      }

      public int size() {
         return this.books.size();
      }
   }
}
