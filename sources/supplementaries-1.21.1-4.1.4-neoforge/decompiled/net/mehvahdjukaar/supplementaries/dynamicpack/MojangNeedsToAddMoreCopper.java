package net.mehvahdjukaar.supplementaries.dynamicpack;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.resources.textures.Palette;
import net.mehvahdjukaar.moonlight.api.resources.textures.Respriter;
import net.mehvahdjukaar.moonlight.api.resources.textures.TextureImage;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class MojangNeedsToAddMoreCopper {
   public static final Boolean CAN_ACTIVATE = false;

   public static void run(ResourceManager manager, ResourceSink sink) {
      if (CAN_ACTIVATE) {
         if (MiscUtils.getFestivity().isAprilsFool()) {
            try {
               TextureImage c0 = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, Blocks.COPPER_BLOCK));

               try {
                  TextureImage c1 = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, Blocks.EXPOSED_COPPER));

                  try {
                     TextureImage c3 = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, Blocks.OXIDIZED_COPPER));

                     try {
                        TextureImage c2 = TextureImage.open(manager, RPUtils.findFirstBlockTextureLocation(manager, Blocks.WEATHERED_COPPER));

                        try {
                           List<List<Palette>> textures = List.of(
                              Palette.fromAnimatedImage(c0), Palette.fromAnimatedImage(c1), Palette.fromAnimatedImage(c2), Palette.fromAnimatedImage(c3)
                           );
                           Random random = new Random();
                           Map<ResourceLocation, Resource> res = manager.listResources("textures/block", t -> t.getPath().endsWith(".png"));

                           for (Entry<ResourceLocation, Resource> r : res.entrySet()) {
                              ResourceLocation relPat = r.getKey().withPath(p -> p.replace("textures/", "").replace(".png", ""));

                              try {
                                 TextureImage toRecolor = TextureImage.open(manager, relPat);

                                 try {
                                    Respriter resp = Respriter.of(toRecolor);
                                    TextureImage recolored = resp.recolor(textures.get(random.nextInt(textures.size())));

                                    try {
                                       sink.addTexture(relPat, recolored);
                                    } catch (Throwable var42) {
                                       if (recolored != null) {
                                          try {
                                             recolored.close();
                                          } catch (Throwable var31) {
                                             var42.addSuppressed(var31);
                                          }
                                       }

                                       throw var42;
                                    }

                                    if (recolored != null) {
                                       recolored.close();
                                    }
                                 } catch (Throwable var45) {
                                    if (toRecolor != null) {
                                       try {
                                          toRecolor.close();
                                       } catch (Throwable var30) {
                                          var45.addSuppressed(var30);
                                       }
                                    }

                                    throw var45;
                                 }

                                 if (toRecolor != null) {
                                    toRecolor.close();
                                 }
                              } catch (Exception var46) {
                              }
                           }

                           Map<ResourceLocation, Resource> res3 = manager.listResources("textures/entity", t -> t.getPath().endsWith(".png"));

                           for (Entry<ResourceLocation, Resource> r : res3.entrySet()) {
                              ResourceLocation relPat = r.getKey().withPath(p -> p.replace("textures/", "").replace(".png", ""));

                              try {
                                 TextureImage toRecolor = TextureImage.open(manager, relPat);

                                 try {
                                    Respriter resp = Respriter.of(toRecolor);
                                    TextureImage recolored = resp.recolor(textures.get(random.nextInt(textures.size())));
                                    sink.addTexture(relPat, recolored);
                                    recolored.close();
                                 } catch (Throwable var40) {
                                    if (toRecolor != null) {
                                       try {
                                          toRecolor.close();
                                       } catch (Throwable var29) {
                                          var40.addSuppressed(var29);
                                       }
                                    }

                                    throw var40;
                                 }

                                 if (toRecolor != null) {
                                    toRecolor.close();
                                 }
                              } catch (Exception var41) {
                              }
                           }

                           Map<ResourceLocation, Resource> res4 = manager.listResources("textures/models", t -> t.getPath().endsWith(".png"));

                           for (Entry<ResourceLocation, Resource> r : res4.entrySet()) {
                              ResourceLocation relPat = r.getKey().withPath(p -> p.replace("textures/", "").replace(".png", ""));

                              try {
                                 TextureImage toRecolor = TextureImage.open(manager, relPat);

                                 try {
                                    Respriter resp = Respriter.of(toRecolor);
                                    TextureImage recolored = resp.recolor(textures.get(random.nextInt(textures.size())));

                                    try {
                                       sink.addTexture(relPat, recolored);
                                    } catch (Throwable var39) {
                                       if (recolored != null) {
                                          try {
                                             recolored.close();
                                          } catch (Throwable var28) {
                                             var39.addSuppressed(var28);
                                          }
                                       }

                                       throw var39;
                                    }

                                    if (recolored != null) {
                                       recolored.close();
                                    }
                                 } catch (Throwable var43) {
                                    if (toRecolor != null) {
                                       try {
                                          toRecolor.close();
                                       } catch (Throwable var27) {
                                          var43.addSuppressed(var27);
                                       }
                                    }

                                    throw var43;
                                 }

                                 if (toRecolor != null) {
                                    toRecolor.close();
                                 }
                              } catch (Exception var44) {
                              }
                           }

                           Palette white = Palette.fromArc(new RGBColor(-1), new RGBColor(-1).asHCL().withLuminance(0.99F).asRGB(), 4);
                           Map<ResourceLocation, Resource> res2 = manager.listResources("textures/colormap", t -> t.getPath().endsWith(".png"));

                           for (Entry<ResourceLocation, Resource> r : res2.entrySet()) {
                              ResourceLocation relPat = r.getKey().withPath(p -> p.replace("textures/", "").replace(".png", ""));

                              try {
                                 TextureImage toRecolor = TextureImage.open(manager, relPat);

                                 try {
                                    toRecolor.forEachFramePixel((frameIndex, globalX, globalY) -> toRecolor.setFramePixel(frameIndex, globalX, globalY, -1));
                                    sink.addAndCloseTexture(relPat, toRecolor);
                                 } catch (Throwable var37) {
                                    if (toRecolor != null) {
                                       try {
                                          toRecolor.close();
                                       } catch (Throwable var26) {
                                          var37.addSuppressed(var26);
                                       }
                                    }

                                    throw var37;
                                 }

                                 if (toRecolor != null) {
                                    toRecolor.close();
                                 }
                              } catch (Exception var38) {
                              }
                           }
                        } catch (Throwable var47) {
                           if (c2 != null) {
                              try {
                                 c2.close();
                              } catch (Throwable var25) {
                                 var47.addSuppressed(var25);
                              }
                           }

                           throw var47;
                        }

                        if (c2 != null) {
                           c2.close();
                        }
                     } catch (Throwable var48) {
                        if (c3 != null) {
                           try {
                              c3.close();
                           } catch (Throwable var24) {
                              var48.addSuppressed(var24);
                           }
                        }

                        throw var48;
                     }

                     if (c3 != null) {
                        c3.close();
                     }
                  } catch (Throwable var49) {
                     if (c1 != null) {
                        try {
                           c1.close();
                        } catch (Throwable var23) {
                           var49.addSuppressed(var23);
                        }
                     }

                     throw var49;
                  }

                  if (c1 != null) {
                     c1.close();
                  }
               } catch (Throwable var50) {
                  if (c0 != null) {
                     try {
                        c0.close();
                     } catch (Throwable var22) {
                        var50.addSuppressed(var22);
                     }
                  }

                  throw var50;
               }

               if (c0 != null) {
                  c0.close();
               }
            } catch (Exception var51) {
            }

            try {
               TextureImage c0 = TextureImage.open(manager, RPUtils.findFirstItemTextureLocation(manager, Items.COPPER_INGOT));

               try {
                  List<Palette> textures = Palette.fromAnimatedImage(c0);
                  Map<ResourceLocation, Resource> res = manager.listResources("textures/item", t -> t.getPath().endsWith(".png"));

                  for (Entry<ResourceLocation, Resource> r : res.entrySet()) {
                     ResourceLocation relPath = r.getKey().withPath(p -> p.replace("textures/", "").replace(".png", ""));

                     try {
                        TextureImage toRecolor = TextureImage.open(manager, relPath);

                        try {
                           Respriter resp = Respriter.of(toRecolor);
                           TextureImage recolored = resp.recolor(textures);

                           try {
                              sink.addTexture(relPath, recolored);
                           } catch (Throwable var32) {
                              if (recolored != null) {
                                 try {
                                    recolored.close();
                                 } catch (Throwable var21) {
                                    var32.addSuppressed(var21);
                                 }
                              }

                              throw var32;
                           }

                           if (recolored != null) {
                              recolored.close();
                           }
                        } catch (Throwable var33) {
                           if (toRecolor != null) {
                              try {
                                 toRecolor.close();
                              } catch (Throwable var20) {
                                 var33.addSuppressed(var20);
                              }
                           }

                           throw var33;
                        }

                        if (toRecolor != null) {
                           toRecolor.close();
                        }
                     } catch (Exception var34) {
                     }
                  }
               } catch (Throwable var35) {
                  if (c0 != null) {
                     try {
                        c0.close();
                     } catch (Throwable var19) {
                        var35.addSuppressed(var19);
                     }
                  }

                  throw var35;
               }

               if (c0 != null) {
                  c0.close();
               }
            } catch (Exception e) {
               boolean var53 = true;
            }
         }
      }
   }

   public static void runTranslations(AfterLanguageLoadEvent lang) {
      if (CAN_ACTIVATE) {
         if (MiscUtils.getFestivity().isAprilsFool()) {
            Random random = new Random();

            try {
               Field f = lang.getClass().getDeclaredField("languageLines");
               f.setAccessible(true);
               Map<String, String> ll = (Map<String, String>)f.get(lang);
               List<String> prefix = List.of("Copper ", "Slightly Weathered Copper ", "Weathered Copper ", "Exposed Copper ", "Oxidized Copper ");
               Map<String, String> toAdd = new HashMap<>();

               for (Item b : BuiltInRegistries.ITEM) {
                  String id = b.getDescriptionId();
                  String existing = lang.getEntry(id);
                  if (existing != null) {
                     String pr = prefix.get(random.nextInt(prefix.size()));
                     toAdd.put(id, pr + existing);
                  }
               }

               ll.putAll(toAdd);
            } catch (Exception var11) {
            }
         }
      }
   }
}
