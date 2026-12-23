package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.map.decoration.MLMapDecorationType;
import net.mehvahdjukaar.supplementaries.common.entities.trades.AdventurerMapsHandler;
import net.mehvahdjukaar.supplementaries.common.utils.IExplorationFunctionExtension;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExplorationMapFunction.class)
public abstract class ExplorationMapFunctionMixin extends LootItemConditionalFunction implements IExplorationFunctionExtension {
   @Mutable
   @Shadow
   @Final
   public static MapCodec<ExplorationMapFunction> CODEC;
   @Shadow
   @Final
   public static TagKey<Structure> DEFAULT_DESTINATION;
   @Shadow
   @Final
   public static Holder<MapDecorationType> DEFAULT_DECORATION;
   @Shadow
   @Final
   public TagKey<Structure> destination;
   @Shadow
   @Final
   public Holder<MapDecorationType> mapDecoration;
   @Shadow
   @Final
   public int searchRadius;
   @Shadow
   @Final
   public boolean skipKnownStructures;
   @Shadow
   @Final
   public byte zoom;
   @Unique
   @Nullable
   Holder<MLMapDecorationType<?, ?>> supplementaries$customDecoration = null;

   protected ExplorationMapFunctionMixin(List<LootItemCondition> predicates) {
      super(predicates);
   }

   @Inject(method = "<clinit>", at = @At("RETURN"))
   private static void supp$modifyCodec(CallbackInfo ci) {
      CODEC = RecordCodecBuilder.mapCodec(
         instance -> commonFields(instance)
            .and(
               instance.group(
                  TagKey.codec(Registries.STRUCTURE)
                     .optionalFieldOf("destination", DEFAULT_DESTINATION)
                     .forGetter(explorationMapFunction -> explorationMapFunction.destination),
                  MapDecorationType.CODEC
                     .optionalFieldOf("decoration", DEFAULT_DECORATION)
                     .forGetter(explorationMapFunction -> explorationMapFunction.mapDecoration),
                  Codec.BYTE.optionalFieldOf("zoom", (byte)2).forGetter(explorationMapFunction -> explorationMapFunction.zoom),
                  Codec.INT.optionalFieldOf("search_radius", 50).forGetter(explorationMapFunction -> explorationMapFunction.searchRadius),
                  Codec.BOOL
                     .optionalFieldOf("skip_existing_chunks", Boolean.TRUE)
                     .forGetter(explorationMapFunction -> explorationMapFunction.skipKnownStructures),
                  MLMapDecorationType.CODEC
                     .optionalFieldOf("custom_decoration")
                     .forGetter(
                        explorationMapFunction -> Optional.ofNullable(
                           ((IExplorationFunctionExtension)explorationMapFunction).supplementaries$getCustomDecoration()
                        )
                     )
               )
            )
            .apply(instance, (lootItemConditions, structureTagKey, mapDecorationTypeHolder, aByte, integer, aBoolean, customDeco) -> {
               ExplorationMapFunction value = new ExplorationMapFunction(lootItemConditions, structureTagKey, mapDecorationTypeHolder, aByte, integer, aBoolean);
               if (value instanceof IExplorationFunctionExtension e) {
                  customDeco.ifPresent(e::supplementaries$setCustomDecoration);
               }

               return value;
            })
      );
   }

   @Inject(
      method = "run",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;"
      ),
      cancellable = true
   )
   public void supp$turnToQuill(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir, @Local Vec3 pos, @Local ServerLevel level) {
      boolean replaceWithQuill = CompatHandler.QUARK && CommonConfigs.Tweaks.REPLACE_VANILLA_MAPS.get();
      if (this.supplementaries$customDecoration != null || replaceWithQuill) {
         Named<Structure> targets = (Named<Structure>)level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(this.destination).orElse(null);
         ResourceLocation marker;
         if (this.supplementaries$customDecoration != null) {
            marker = ResourceLocation.parse(this.supplementaries$customDecoration.getRegisteredName());
         } else if (this.mapDecoration == DEFAULT_DECORATION && !this.destination.equals(StructureTags.ON_WOODLAND_EXPLORER_MAPS)) {
            marker = null;
         } else {
            marker = ResourceLocation.parse(this.mapDecoration.getRegisteredName());
         }

         int radius = this.searchRadius;
         if (replaceWithQuill) {
            radius = Math.max(radius, CommonConfigs.Tweaks.QUILL_MIN_SEARCH_RADIUS.get());
         }

         cir.setReturnValue(
            AdventurerMapsHandler.createMapOrQuill(
               context.getLevel(), BlockPos.containing(pos), targets, radius, this.skipKnownStructures, this.zoom, marker, null, 0, replaceWithQuill
            )
         );
      }
   }

   @Override
   public Holder<MLMapDecorationType<?, ?>> supplementaries$getCustomDecoration() {
      return this.supplementaries$customDecoration;
   }

   @Override
   public void supplementaries$setCustomDecoration(Holder<MLMapDecorationType<?, ?>> resourceLocation) {
      this.supplementaries$customDecoration = resourceLocation;
   }
}
