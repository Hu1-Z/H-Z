package net.mehvahdjukaar.supplementaries.dynamicpack;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.misc.IProgressTracker;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.StaticResource;
import net.mehvahdjukaar.moonlight.api.resources.assets.LangBuilder;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicClientResourceProvider;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.resources.textures.Palette;
import net.mehvahdjukaar.moonlight.api.resources.textures.Respriter;
import net.mehvahdjukaar.moonlight.api.resources.textures.SpriteUtils;
import net.mehvahdjukaar.moonlight.api.resources.textures.TextureCollager;
import net.mehvahdjukaar.moonlight.api.resources.textures.TextureImage;
import net.mehvahdjukaar.moonlight.api.resources.textures.TextureOps;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.TextHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.BlackboardTextureManager;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.client.renderers.SlimedRenderTypes;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsClient;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.VanillaBackportCompat;
import net.mehvahdjukaar.supplementaries.reg.ModConstants;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.ItemOverride.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import org.jetbrains.annotations.Nullable;

public class ModClientDynamicResources extends DynamicClientResourceProvider {
   public ModClientDynamicResources() {
      super(Supplementaries.res("generated_pack"), ClientConfigs.General.DYNAMIC_ASSETS_GEN_MODE.get().toStrategy());
   }

   private static TextureImage createWaySignItemTexture(ResourceManager manager, WoodType wood, Respriter respriter) throws IOException {
      Item signItem = wood.getItemOfThis("sign");
      if (signItem != null) {
         TextureImage vanillaSign = TextureImage.open(manager, RPUtils.findFirstItemTextureLocation(manager, signItem));

         label123: {
            TextureImage var10;
            try {
               TextureImage signMask;
               label125: {
                  signMask = TextureImage.open(manager, Supplementaries.res("item/way_signs/sign_board_mask"));

                  try {
                     List<Palette> targetPalette = Palette.fromAnimatedImage(vanillaSign, signMask);

                     try {
                        TextureImage scribbles = recolorFromVanilla(
                           manager,
                           vanillaSign,
                           Supplementaries.res("item/way_signs/sign_scribbles_mask"),
                           Supplementaries.res("item/way_signs/scribbles_template")
                        );

                        try {
                           TextureImage newImage = respriter.recolor(targetPalette);
                           boolean wasOpen = newImage.isAllocated();
                           TextureOps.applyOverlay(newImage, new TextureImage[]{scribbles});
                           if (wasOpen && !newImage.isAllocated()) {
                              throw new RuntimeException("Texture was closed during overlay application");
                           }

                           var10 = newImage;
                        } catch (Throwable var16) {
                           if (scribbles != null) {
                              try {
                                 scribbles.close();
                              } catch (Throwable var14) {
                                 var16.addSuppressed(var14);
                              }
                           }

                           throw var16;
                        }

                        if (scribbles != null) {
                           scribbles.close();
                        }
                        break label125;
                     } catch (Exception e) {
                        Supplementaries.LOGGER.error("Failed to apply sign scribbles overlay for {} : ", wood, e);
                     }
                  } catch (Throwable var18) {
                     if (signMask != null) {
                        try {
                           signMask.close();
                        } catch (Throwable var13) {
                           var18.addSuppressed(var13);
                        }
                     }

                     throw var18;
                  }

                  if (signMask != null) {
                     signMask.close();
                  }
                  break label123;
               }

               if (signMask != null) {
                  signMask.close();
               }
            } catch (Throwable var19) {
               if (vanillaSign != null) {
                  try {
                     vanillaSign.close();
                  } catch (Throwable var12) {
                     var19.addSuppressed(var12);
                  }
               }

               throw var19;
            }

            if (vanillaSign != null) {
               vanillaSign.close();
            }

            return var10;
         }

         if (vanillaSign != null) {
            vanillaSign.close();
         }
      }

      TextureImage plankPalette = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, wood.planks));

      TextureImage var22;
      try {
         Palette targetPalette = SpriteUtils.extrapolateWoodItemPalette(plankPalette);
         var22 = respriter.recolor(targetPalette);
      } catch (Throwable var15) {
         if (plankPalette != null) {
            try {
               plankPalette.close();
            } catch (Throwable var11) {
               var15.addSuppressed(var11);
            }
         }

         throw var15;
      }

      if (plankPalette != null) {
         plankPalette.close();
      }

      return var22;
   }

   private static void generateTagTranslations() {
      JsonObject jo = new JsonObject();

      for (Entry<ResourceLocation, Resource> e : ModServerDynamicResources.TAG_TRANSLATION_HACK.entrySet()) {
         ResourceLocation id = e.getKey();
         if (id.getNamespace().equals("supplementaries")) {
            String path = id.getPath();
            path = path.replace("tags/", "").replace(".json", "");
            String tr = path.substring(path.lastIndexOf("/") + 1);
            jo.addProperty("supplementaries:" + path, TextHelper.getReadableName(tr));
         }
      }
   }

   @Nullable
   private static TextureImage recolorFromVanilla(
      ResourceManager manager, TextureImage vanillaTexture, ResourceLocation vanillaMask, ResourceLocation templateTexture
   ) {
      try {
         TextureImage scribbleMask = TextureImage.open(manager, vanillaMask);

         TextureImage var8;
         try {
            TextureImage template = TextureImage.open(manager, templateTexture);

            try {
               Respriter respriter = Respriter.of(template);
               Palette palette = Palette.fromImage(vanillaTexture, scribbleMask);
               var8 = respriter.recolor(palette);
            } catch (Throwable var11) {
               if (template != null) {
                  try {
                     template.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (template != null) {
               template.close();
            }
         } catch (Throwable var12) {
            if (scribbleMask != null) {
               try {
                  scribbleMask.close();
               } catch (Throwable var9) {
                  var12.addSuppressed(var9);
               }
            }

            throw var12;
         }

         if (scribbleMask != null) {
            scribbleMask.close();
         }

         return var8;
      } catch (Exception var13) {
         return null;
      }
   }

   public boolean canUseExternalResourcePacks() {
      return ClientConfigs.CONFIG_HOLDER != null && ClientConfigs.General.USE_EXTERNAL_RESOURCE_PACK.get();
   }

   protected Collection<String> gatherSupportedNamespaces() {
      return List.of("minecraft");
   }

   public boolean needsToRegenerate() {
      return super.needsToRegenerate() || PlatHelper.isDev();
   }

   public void reload(ResourceManager manager, IProgressTracker reporter) {
      MapTintColorsClient.clearColorCache();
      SlimedRenderTypes.clearRenderTypeCache();
      BlackboardTextureManager.closeAll();
      super.reload(manager, reporter);
      GlobeManager.refreshColorsAndTextures(manager);
      ColorHelper.refreshBubbleColors(manager);
      TextUtils.clearCachedTexts();
   }

   public void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
      executor.accept((manager, sink) -> {
         this.addHeads(manager, sink);
         this.addRopeArrowModel(manager, sink);
         this.addTatteredBook(manager, sink);
         this.addMissingFlagPatterns(manager, sink);
         this.moveGates(manager, sink);
         MojangNeedsToAddMoreCopper.run(manager, sink);
      });
      executor.accept(this::addWaySignsAssets);
      executor.accept(this::addBoatTextures);
   }

   private void moveGates(ResourceManager manager, ResourceSink sink) {
      if (CompatHandler.QUARK && !CommonConfigs.Building.GOLD_BARS_ENABLED.get()) {
         sink.copyResource(
            manager,
            ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_bottom_old")),
            ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_bottom")),
            false
         );
         sink.copyResource(
            manager,
            ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_top_old")),
            ResType.BLOCK_TEXTURES.getPath(Supplementaries.res("gold_gate_top")),
            false
         );
      }

      if (MiscUtils.getFestivity().isChristmas()) {
         sink.copyResource(
            manager,
            ResType.ITEM_TEXTURES.getPath(Supplementaries.res("party_hat")),
            ResType.ITEM_TEXTURES.getPath(Supplementaries.res("party_hat_christmas")),
            false
         );
      }

      if (CompatHandler.VANILLA_BACKPORT) {
         VanillaBackportCompat.swapDeepslateLampTexture(manager, sink);
      }
   }

   private void addMissingFlagPatterns(ResourceManager manager, ResourceSink sink) {
      Map<ResourceLocation, Resource> textures = manager.listResources(
         "textures/entity/banner",
         resourceLocation -> resourceLocation.getPath().endsWith(".png") && !resourceLocation.getPath().replace("textures/entity/banner/", "").contains("/")
      );
      TextureCollager collager = TextureCollager.builder(64, 64, 32, 16).copyFrom(3, 13, 16, 16).to(6, 2, 12, 12).bilinearScaling().build();

      for (ResourceLocation id : textures.keySet()) {
         String namespace = id.getNamespace();
         if (!namespace.equals("minecraft")) {
            String name = id.getPath().replace("textures/entity/banner/", "");
            ResourceLocation newPath = Supplementaries.res("entity/banner/flags/" + id.getNamespace() + "/" + name.substring(0, name.length() - 4));
            sink.addTextureUnlessPresent(manager, newPath, () -> {
               try {
                  TextureImage oldText = TextureImage.open(manager, id.withPath(p -> p.replace("textures/", "")));

                  TextureImage var5;
                  try {
                     TextureImage newImage = TextureOps.createScaled(oldText, 0.5F, 0.25F);
                     newImage.clear();
                     collager.apply(oldText, newImage);
                     var5 = newImage;
                  } catch (Throwable var7x) {
                     if (oldText != null) {
                        try {
                           oldText.close();
                        } catch (Throwable var6x) {
                           var7x.addSuppressed(var6x);
                        }
                     }

                     throw var7x;
                  }

                  if (oldText != null) {
                     oldText.close();
                  }

                  return var5;
               } catch (Exception e) {
                  throw new RuntimeException(e);
               }
            });
         }
      }
   }

   private void addWaySignsAssets(ResourceManager manager, ResourceSink sink) {
      StaticResource spItemModel = StaticResource.getOrThrow(manager, ResType.ITEM_MODELS.getPath(Supplementaries.res("way_sign_oak")));
      StaticResource spBlockModel = StaticResource.getOrThrow(
         manager, ResType.MODELS.getPath(Supplementaries.res("special_models/block/way_signs/way_sign_oak"))
      );
      ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
         if (wood != VanillaWoodTypes.OAK) {
            String id = Utils.getID(sign).getPath();

            try {
               sink.addSimilarJsonResource(manager, spItemModel, "way_sign_oak", id);
               sink.addSimilarJsonResource(manager, spBlockModel, "way_sign_oak", id);
            } catch (Exception e) {
               Supplementaries.LOGGER.error("Failed to generate sign post models for {} : ", sign, e);
            }
         }
      });

      try {
         TextureImage template = TextureImage.open(manager, Supplementaries.res("item/way_signs/template"));

         try {
            Respriter respriter = Respriter.of(template);
            ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
               if (wood != VanillaWoodTypes.OAK) {
                  ResourceLocation textureRes = Supplementaries.res("item/way_signs/" + Utils.getID(sign).getPath());
                  sink.addTextureUnlessPresent(manager, textureRes, () -> createWaySignItemTexture(manager, wood, respriter));
               }
            });
         } catch (Throwable var10) {
            if (template != null) {
               try {
                  template.close();
               } catch (Throwable var7) {
                  var10.addSuppressed(var7);
               }
            }

            throw var10;
         }

         if (template != null) {
            template.close();
         }
      } catch (Exception ex) {
         Supplementaries.LOGGER.error("Could not generate any Sign Post item texture : ", ex);
      }

      try {
         TextureImage template = TextureImage.open(manager, Supplementaries.res("block/way_signs/way_sign_oak"));

         try {
            Respriter respriter = Respriter.of(template);
            ModRegistry.WAY_SIGN_ITEMS.forEach((wood, sign) -> {
               if (wood != VanillaWoodTypes.OAK) {
                  ResourceLocation textureRes = Supplementaries.res("block/way_signs/" + Utils.getID(sign).getPath());
                  sink.addTextureUnlessPresent(manager, textureRes, () -> {
                     try {
                        TextureImage plankTexture = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, wood.planks));

                        TextureImage var5x;
                        try {
                           Palette palette = Palette.fromImage(plankTexture);
                           var5x = respriter.recolor(palette);
                        } catch (Throwable var7x) {
                           if (plankTexture != null) {
                              try {
                                 plankTexture.close();
                              } catch (Throwable var6x) {
                                 var7x.addSuppressed(var6x);
                              }
                           }

                           throw var7x;
                        }

                        if (plankTexture != null) {
                           plankTexture.close();
                        }

                        return var5x;
                     } catch (Exception e) {
                        throw new RuntimeException(e);
                     }
                  });
               }
            });
         } catch (Throwable var8) {
            if (template != null) {
               try {
                  template.close();
               } catch (Throwable var6) {
                  var8.addSuppressed(var6);
               }
            }

            throw var8;
         }

         if (template != null) {
            template.close();
         }
      } catch (Exception ex) {
         Supplementaries.LOGGER.error("Could not generate any Way Sign block texture : ", ex);
      }
   }

   private void addTatteredBook(ResourceManager manager, ResourceSink sink) {
      if (CommonConfigs.Tools.ANTIQUE_INK_ENABLED.get()) {
         sink.appendModelOverride(
            manager,
            ResourceLocation.withDefaultNamespace("written_book"),
            e -> e.add(
               new ItemOverride(
                  ResourceLocation.withDefaultNamespace("item/written_book_tattered"), List.of(new Predicate(Supplementaries.res("antique_ink"), 1.0F))
               )
            )
         );
         sink.appendModelOverride(
            manager,
            ResourceLocation.withDefaultNamespace("filled_map"),
            e -> e.add(
               new ItemOverride(ResourceLocation.withDefaultNamespace("item/antique_map"), List.of(new Predicate(Supplementaries.res("antique_ink"), 1.0F)))
            )
         );
      }
   }

   private void addRopeArrowModel(ResourceManager manager, ResourceSink sink) {
      if (CommonConfigs.Tools.ROPE_ARROW_ENABLED.get()) {
         sink.appendModelOverride(
            manager,
            ResourceLocation.withDefaultNamespace("crossbow"),
            e -> e.add(
               new ItemOverride(
                  ResourceLocation.withDefaultNamespace("item/crossbow_rope_arrow"),
                  List.of(new Predicate(ResourceLocation.withDefaultNamespace("charged"), 1.0F), new Predicate(Supplementaries.res("rope_arrow"), 1.0F))
               )
            )
         );
      }
   }

   private void addHeads(ResourceManager manager, ResourceSink sink) {
      if (CommonConfigs.Redstone.ENDERMAN_HEAD_ENABLED.get() && ClientConfigs.Tweaks.HEAD_VANILLA.get()) {
         try {
            TextureImage text = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/enderman/enderman"));

            try {
               TextureImage eyeText = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/enderman/enderman_eyes"));

               try {
                  sink.addTexture(Supplementaries.res("entity/enderman_head"), text);
                  sink.addTexture(Supplementaries.res("entity/enderman_head_eyes"), eyeText);
               } catch (Throwable var14) {
                  if (eyeText != null) {
                     try {
                        eyeText.close();
                     } catch (Throwable var10) {
                        var14.addSuppressed(var10);
                     }
                  }

                  throw var14;
               }

               if (eyeText != null) {
                  eyeText.close();
               }
            } catch (Throwable var15) {
               if (text != null) {
                  try {
                     text.close();
                  } catch (Throwable var9) {
                     var15.addSuppressed(var9);
                  }
               }

               throw var15;
            }

            if (text != null) {
               text.close();
            }
         } catch (Exception var16) {
         }
      }

      if (CommonConfigs.Building.SPIDER_HEAD_ENABLED.get() && ClientConfigs.Tweaks.HEAD_VANILLA.get()) {
         try {
            TextureImage text = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/spider/spider"));

            try {
               TextureImage eyeText = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/spider_eyes"));

               try {
                  sink.addTexture(Supplementaries.res("entity/spider_head"), text);
                  sink.addTexture(Supplementaries.res("entity/spider_head_eyes"), eyeText);
               } catch (Throwable var11) {
                  if (eyeText != null) {
                     try {
                        eyeText.close();
                     } catch (Throwable var8) {
                        var11.addSuppressed(var8);
                     }
                  }

                  throw var11;
               }

               if (eyeText != null) {
                  eyeText.close();
               }
            } catch (Throwable var12) {
               if (text != null) {
                  try {
                     text.close();
                  } catch (Throwable var7) {
                     var12.addSuppressed(var7);
                  }
               }

               throw var12;
            }

            if (text != null) {
               text.close();
            }
         } catch (Exception var13) {
         }
      }
   }

   public void addBoatTextures(ResourceManager manager, ResourceSink sink) {
      StaticResource itemModel = StaticResource.getOrLog(manager, ResType.ITEM_MODELS.getPath(Supplementaries.res("cannon_boat_oak")));
      ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, sled) -> {
         if (wood != VanillaWoodTypes.OAK) {
            try {
               sink.addSimilarJsonResource(manager, itemModel, "cannon_boat_oak", wood.getVariantId(ModConstants.cannonBoatBaseName(wood)));
            } catch (Exception ex) {
               Supplementaries.LOGGER.error("Failed to generate Cannon Boat item model for {} : {}", sled, exx);
            }
         }
      });

      try {
         TextureImage template = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/boat/oak"));

         try {
            TextureImage bambooTemplate = TextureImage.open(manager, ResourceLocation.withDefaultNamespace("entity/boat/bamboo"));

            try {
               Respriter respriter = Respriter.of(template);
               Respriter respriter2 = Respriter.of(bambooTemplate);
               ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, sled) -> {
                  if (wood != VanillaWoodTypes.OAK) {
                     ResourceLocation textureRes = Supplementaries.res("entity/cannon_boat/" + wood.getTexturePath());
                     sink.addTextureUnlessPresent(manager, textureRes, () -> {
                        try {
                           TextureImage plankTexture = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, wood.planks));

                           TextureImage var7x;
                           try {
                              Palette targetPalette = Palette.fromImage(plankTexture);
                              Respriter r = wood.isBambooLike() ? respriter2 : respriter;
                              var7x = r.recolor(targetPalette);
                           } catch (Throwable var9x) {
                              if (plankTexture != null) {
                                 try {
                                    plankTexture.close();
                                 } catch (Throwable var8x) {
                                    var9x.addSuppressed(var8x);
                                 }
                              }

                              throw var9x;
                           }

                           if (plankTexture != null) {
                              plankTexture.close();
                           }

                           return var7x;
                        } catch (Exception e) {
                           throw new RuntimeException(e);
                        }
                     });
                  }
               });
            } catch (Throwable var15) {
               if (bambooTemplate != null) {
                  try {
                     bambooTemplate.close();
                  } catch (Throwable var11) {
                     var15.addSuppressed(var11);
                  }
               }

               throw var15;
            }

            if (bambooTemplate != null) {
               bambooTemplate.close();
            }
         } catch (Throwable var16) {
            if (template != null) {
               try {
                  template.close();
               } catch (Throwable var10) {
                  var16.addSuppressed(var10);
               }
            }

            throw var16;
         }

         if (template != null) {
            template.close();
         }
      } catch (Exception ex) {
         Supplementaries.LOGGER.error("Could not generate any sled entity texture : ", ex);
      }

      try {
         TextureImage template = TextureImage.open(manager, Supplementaries.res("item/cannon_boat/cannon_boat_oak"));

         try {
            TextureImage boatMask = TextureImage.open(manager, Supplementaries.res("item/cannon_boat/mask"));

            try {
               Palette palette = Palette.fromImage(template, boatMask);
               Respriter respriter = Respriter.ofPalette(template, palette);
               ModRegistry.CANNON_BOAT_ITEMS.forEach((wood, boat) -> {
                  if (wood != VanillaWoodTypes.OAK) {
                     ResourceLocation textureRes = Supplementaries.res("item/cannon_boat/" + Utils.getID(boat).getPath());
                     sink.addTextureUnlessPresent(manager, textureRes, () -> this.createBoatItemTexture(manager, wood, respriter));
                  }
               });
            } catch (Throwable var12) {
               if (boatMask != null) {
                  try {
                     boatMask.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }
               }

               throw var12;
            }

            if (boatMask != null) {
               boatMask.close();
            }
         } catch (Throwable var13) {
            if (template != null) {
               try {
                  template.close();
               } catch (Throwable var8) {
                  var13.addSuppressed(var8);
               }
            }

            throw var13;
         }

         if (template != null) {
            template.close();
         }
      } catch (Exception ex) {
         Supplementaries.LOGGER.error("Could not generate any Cannon Boat item texture : ", ex);
      }
   }

   @Nullable
   private TextureImage createBoatItemTexture(ResourceManager manager, WoodType wood, Respriter respriter) {
      TextureImage newImage = null;
      Item boat = wood.getItemOfThis("boat");
      if (boat != null) {
         try {
            TextureImage vanillaBoat = TextureImage.open(manager, RPUtils.findFirstItemTextureLocation(manager, boat));

            try {
               Palette targetPalette = Palette.fromImage(vanillaBoat);
               newImage = respriter.recolor(targetPalette);
            } catch (Throwable var13) {
               if (vanillaBoat != null) {
                  try {
                     vanillaBoat.close();
                  } catch (Throwable var10) {
                     var13.addSuppressed(var10);
                  }
               }

               throw var13;
            }

            if (vanillaBoat != null) {
               vanillaBoat.close();
            }
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      if (newImage == null) {
         try {
            TextureImage plankPalette = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, wood.planks));

            try {
               Palette targetPalette = SpriteUtils.extrapolateWoodItemPalette(plankPalette);
               newImage = respriter.recolor(targetPalette);
            } catch (Throwable var11) {
               if (plankPalette != null) {
                  try {
                     plankPalette.close();
                  } catch (Throwable var9) {
                     var11.addSuppressed(var9);
                  }
               }

               throw var11;
            }

            if (plankPalette != null) {
               plankPalette.close();
            }
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      return newImage;
   }

   public void addDynamicTranslations(AfterLanguageLoadEvent lang) {
      MojangNeedsToAddMoreCopper.runTranslations(lang);
      ModRegistry.WAY_SIGN_ITEMS.forEach((type, item) -> LangBuilder.addDynamicEntry(lang, "item.supplementaries.way_sign", type, item));
      ModRegistry.CANNON_BOAT_ITEMS
         .forEach((type, item) -> LangBuilder.addDynamicEntry(lang, "item.supplementaries." + ModConstants.cannonBoatBaseName(type), type, item));
      String bambooSpikes = lang.getEntry("item.supplementaries.bamboo_spikes_tipped.effect");
      if (bambooSpikes != null) {
         for (Potion p : BuiltInRegistries.POTION) {
            Optional<Holder<Potion>> holder = Optional.of(BuiltInRegistries.POTION.wrapAsHolder(p));
            String key = Potion.getName(holder, "item.supplementaries.bamboo_spikes_tipped.effect.");
            String arrowName = lang.getEntry(Potion.getName(holder, "item.minecraft.tipped_arrow.effect."));
            if (arrowName == null) {
               lang.addEntry(key, String.format(bambooSpikes, TextHelper.getReadableName(Utils.getID(p).getPath())));
            } else {
               lang.addEntry(key, String.format(bambooSpikes, TextHelper.getReadableName(arrowName.toLowerCase(Locale.ROOT).replace("arrow of ", ""))));
            }
         }
      }
   }
}
