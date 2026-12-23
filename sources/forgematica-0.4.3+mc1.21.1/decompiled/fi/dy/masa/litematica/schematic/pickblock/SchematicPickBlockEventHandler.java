package fi.dy.masa.litematica.schematic.pickblock;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.interfaces.ISchematicPickBlockEventListener;
import fi.dy.masa.litematica.interfaces.ISchematicPickBlockEventManager;
import fi.dy.masa.litematica.interfaces.ISchematicPickBlockSlotHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class SchematicPickBlockEventHandler implements ISchematicPickBlockEventManager {
   private static final SchematicPickBlockEventHandler INSTANCE = new SchematicPickBlockEventHandler();
   private final List<ISchematicPickBlockEventListener> handlers = new ArrayList<>();
   private ItemStack pickStack = ItemStack.EMPTY;
   private ISchematicPickBlockSlotHandler slotHandler = null;
   private boolean processingCancelled = false;
   private Supplier<String> processingCanceledBy = () -> "not_cancelled";

   public static SchematicPickBlockEventHandler getInstance() {
      return INSTANCE;
   }

   private SchematicPickBlockEventHandler() {
   }

   @Override
   public void registerSchematicPickBlockEventListener(@Nonnull ISchematicPickBlockEventListener listener) {
      if (!this.handlers.contains(listener)) {
         this.handlers.add(listener);
      }
   }

   @Override
   public SchematicPickBlockEventResult invokeRedirectPickBlockStack(ISchematicPickBlockEventListener listener, ItemStack newStack) {
      if (!this.pickStack.isEmpty()) {
         return SchematicPickBlockEventResult.ERROR;
      }

      this.pickStack = newStack.copy();
      return SchematicPickBlockEventResult.SUCCESS;
   }

   @Override
   public SchematicPickBlockEventResult invokeRedirectPickBlockSlotHandler(
      ISchematicPickBlockEventListener listener, ISchematicPickBlockSlotHandler slotHandler
   ) {
      if (this.slotHandler != null) {
         return SchematicPickBlockEventResult.ERROR;
      }

      this.slotHandler = slotHandler;
      return SchematicPickBlockEventResult.SUCCESS;
   }

   public boolean hasPickStack() {
      return !this.pickStack.isEmpty();
   }

   public boolean hasSlotHandler() {
      return this.slotHandler != null;
   }

   public boolean isProcessingCancelled() {
      return this.processingCancelled;
   }

   public ItemStack getPickStack() {
      return this.pickStack;
   }

   public Supplier<String> getProcessingCanceledBy() {
      return this.processingCanceledBy;
   }

   @Internal
   public boolean executePickBlockHandler(Level world, BlockPos pos, ItemStack stack) {
      if (this.slotHandler != null) {
         SchematicPickBlockEventResult result = this.slotHandler.executePickBlock(world, pos, stack);
         if (result == SchematicPickBlockEventResult.CANCEL) {
            Litematica.LOGGER
               .warn("SchematicPickBlockEventHandler: Processing cancelled by: {} during 'executePickBlockHandler'", this.slotHandler.getName().get());
            this.processingCancelled = true;
            this.processingCanceledBy = this.slotHandler.getName();
            return true;
         }

         if (result == SchematicPickBlockEventResult.ERROR) {
            Litematica.LOGGER.error("SchematicPickBlockEventHandler: Error processing 'executePickBlockHandler' from: {}", this.slotHandler.getName().get());
         }
      }

      return false;
   }

   @Internal
   public boolean onSchematicPickBlockStart(boolean closest) {
      for (ISchematicPickBlockEventListener handler : this.handlers) {
         if (this.isProcessingCancelled()) {
            handler.onSchematicPickBlockCancelled(this.getProcessingCanceledBy());
         } else {
            SchematicPickBlockEventResult result = handler.onSchematicPickBlockStart(closest);
            if (result == SchematicPickBlockEventResult.CANCEL) {
               Litematica.LOGGER
                  .warn("SchematicPickBlockEventHandler: Processing cancelled by: {} during 'onSchematicPickBlockStart'", handler.getName().get());
               this.processingCancelled = true;
               this.processingCanceledBy = handler.getName();
            } else if (result == SchematicPickBlockEventResult.ERROR) {
               Litematica.LOGGER.error("SchematicPickBlockEventHandler: Error processing 'onSchematicPickBlockStart' from: {}", handler.getName().get());
            }
         }
      }

      return this.isProcessingCancelled();
   }

   @Internal
   public boolean onSchematicPickBlockPreGather(Level schematicWorld, BlockPos pos, BlockState expectedState) {
      for (ISchematicPickBlockEventListener handler : this.handlers) {
         if (this.isProcessingCancelled()) {
            handler.onSchematicPickBlockCancelled(this.getProcessingCanceledBy());
         } else {
            SchematicPickBlockEventResult result = handler.onSchematicPickBlockPreGather(schematicWorld, pos, expectedState);
            if (result == SchematicPickBlockEventResult.CANCEL) {
               Litematica.LOGGER
                  .warn("SchematicPickBlockEventHandler: Processing cancelled by: {} during 'onSchematicPickBlockPreGather'", handler.getName().get());
               this.processingCancelled = true;
               this.processingCanceledBy = handler.getName();
            } else if (result == SchematicPickBlockEventResult.ERROR) {
               Litematica.LOGGER.error("SchematicPickBlockEventHandler: Error processing 'onSchematicPickBlockPreGather' from: {}", handler.getName().get());
            }
         }
      }

      return this.isProcessingCancelled();
   }

   @Internal
   public boolean onSchematicPickBlockPrePick(Level schematicWorld, BlockPos pos, BlockState expectedState, ItemStack stack) {
      for (ISchematicPickBlockEventListener handler : this.handlers) {
         if (this.isProcessingCancelled()) {
            handler.onSchematicPickBlockCancelled(this.getProcessingCanceledBy());
         } else {
            SchematicPickBlockEventResult result = handler.onSchematicPickBlockPrePick(schematicWorld, pos, expectedState, stack);
            if (result == SchematicPickBlockEventResult.CANCEL) {
               Litematica.LOGGER
                  .warn("SchematicPickBlockEventHandler: Processing cancelled by: {} during 'onSchematicPickBlockPrePick'", handler.getName().get());
               this.processingCancelled = true;
               this.processingCanceledBy = handler.getName();
            } else if (result == SchematicPickBlockEventResult.ERROR) {
               Litematica.LOGGER.error("SchematicPickBlockEventHandler: Error processing 'onSchematicPickBlockPrePick' from: {}", handler.getName().get());
            }
         }
      }

      return this.isProcessingCancelled();
   }

   @Internal
   public void onSchematicPickBlockSuccess() {
      for (ISchematicPickBlockEventListener handler : this.handlers) {
         if (this.isProcessingCancelled()) {
            handler.onSchematicPickBlockCancelled(this.getProcessingCanceledBy());
         } else {
            handler.onSchematicPickBlockSuccess();
         }
      }
   }
}
