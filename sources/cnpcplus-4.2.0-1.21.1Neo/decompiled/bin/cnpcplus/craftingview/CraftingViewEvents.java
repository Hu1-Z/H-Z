package bin.cnpcplus.craftingview;

import bin.cnpcplus.config.CnpcPlusConfig;
import bin.cnpcplus.craftingview.network.PacketFillCraftingGrid;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.client.event.ScreenEvent.MouseScrolled.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.player.GuiNpcCarpentryBench;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public final class CraftingViewEvents {
   private static RecipePanel activePanel;
   private static int reloadTicker;

   private CraftingViewEvents() {
   }

   @SubscribeEvent
   public static void onScreenOpen(Opening event) {
      syncActivePanel(event.getNewScreen());
   }

   @SubscribeEvent
   public static void onRenderPost(Post event) {
      syncActivePanel(event.getScreen());
      if (activePanel != null) {
         if (++reloadTicker % 40 == 0) {
            activePanel.reload();
         }

         Screen screen = event.getScreen();
         int gl = getGuiLeft(screen);
         int gt = getGuiTop(screen);
         if (gl >= 0) {
            RecipePanelRenderer.render(event.getGuiGraphics(), screen, activePanel, event.getMouseX(), event.getMouseY(), gl, gt);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onMouseScroll(Pre event) {
      if (activePanel != null) {
         if (++reloadTicker % 40 == 0) {
            activePanel.reload();
         }

         Screen screen = event.getScreen();
         int gl = getGuiLeft(screen);
         int gt = getGuiTop(screen);
         if (gl >= 0) {
            int mx = (int)event.getMouseX();
            int my = (int)event.getMouseY();
            if (RecipePanelRenderer.isPanelHit(activePanel, gl, gt, mx, my)) {
               activePanel.scroll(event.getScrollDeltaY() > 0.0 ? -1 : 1);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onMouseClick(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre event) {
      if (activePanel != null) {
         if (++reloadTicker % 40 == 0) {
            activePanel.reload();
         }

         Screen screen = event.getScreen();
         int gl = getGuiLeft(screen);
         int gt = getGuiTop(screen);
         if (gl >= 0) {
            if (event.getButton() == 0) {
               int mx = (int)event.getMouseX();
               int my = (int)event.getMouseY();
               if (!RecipePanelRenderer.isPanelHit(activePanel, gl, gt, mx, my)) {
                  activePanel.searchField.setFocused(false);
                  if (activePanel.getSelectedRecipe() != null) {
                     activePanel.selectRecipe(null);
                  }
               } else {
                  event.setCanceled(true);
                  if (RecipePanelRenderer.isCollapseButtonHit(activePanel, gl, gt, mx, my)) {
                     playClick();
                     activePanel.toggleCollapsed();
                  } else if (!activePanel.isCollapsed()) {
                     if (RecipePanelRenderer.isOverlayHit(activePanel, gl, gt, mx, my)) {
                        playClick();
                        activePanel.selectRecipe(null);
                     } else {
                        activePanel.searchField.mouseClicked(mx, my, 0);
                        int rowIdx = RecipePanelRenderer.getRecipeRowHit(activePanel, gl, gt, mx, my);
                        if (rowIdx >= 0) {
                           List<RecipeView> visible = activePanel.getVisible();
                           if (rowIdx < visible.size()) {
                              RecipeView recipe = visible.get(rowIdx);
                              if (RecipePanelRenderer.isPlusButtonHit(activePanel, gl, gt, mx, my, rowIdx)) {
                                 playClick();
                                 PacketDistributor.sendToServer(new PacketFillCraftingGrid(recipe.id), new CustomPacketPayload[0]);
                              } else if (recipe.equals(activePanel.getSelectedRecipe())) {
                                 playClick();
                                 activePanel.selectRecipe(null);
                              } else {
                                 playClick();
                                 activePanel.selectRecipe(recipe);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onKeyPressed(net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre event) {
      if (activePanel != null && !activePanel.isCollapsed()) {
         if (activePanel.searchField.isFocused()) {
            if (activePanel.searchField.keyPressed(event.getKeyCode(), event.getScanCode(), event.getModifiers())) {
               activePanel.rebuildFiltered();
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onCharTyped(net.neoforged.neoforge.client.event.ScreenEvent.CharacterTyped.Pre event) {
      if (activePanel != null && !activePanel.isCollapsed()) {
         if (activePanel.searchField.isFocused()) {
            if (activePanel.searchField.charTyped(event.getCodePoint(), event.getModifiers())) {
               activePanel.rebuildFiltered();
               event.setCanceled(true);
            }
         }
      }
   }

   private static void syncActivePanel(Screen screen) {
      if (!(Boolean)CnpcPlusConfig.CRAFTING_VIEW_ENABLED.get()) {
         activePanel = null;
      } else {
         boolean target = screen instanceof GuiNpcCarpentryBench || screen instanceof CraftingScreen;
         if (!target) {
            activePanel = null;
         } else {
            boolean anvil = screen instanceof GuiNpcCarpentryBench;
            if (activePanel == null || activePanel.isAnvil() != anvil) {
               activePanel = new RecipePanel(anvil);
            }
         }
      }
   }

   private static void playClick() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }

   private static int getGuiLeft(Screen screen) {
      try {
         Field f = findField(screen.getClass(), "guiLeft");
         if (f != null) {
            f.setAccessible(true);
            return f.getInt(screen);
         }
      } catch (Throwable var3) {
      }

      if (screen instanceof AbstractContainerScreen<?> acs) {
         return acs.getGuiLeft();
      } else {
         try {
            Field f = screen.getClass().getField("leftPos");
            return f.getInt(screen);
         } catch (Throwable var6) {
            try {
               Field f = screen.getClass().getField("guiLeft");
               return f.getInt(screen);
            } catch (Throwable var5) {
               for (Class<?> c = screen.getClass(); c != null; c = c.getSuperclass()) {
                  try {
                     Field f = c.getDeclaredField("leftPos");
                     f.setAccessible(true);
                     return f.getInt(screen);
                  } catch (Throwable ignored) {
                  }
               }

               return -1;
            }
         }
      }
   }

   private static Field findField(Class<?> c, String name) {
      while (c != null) {
         try {
            return c.getDeclaredField(name);
         } catch (NoSuchFieldException e) {
            c = c.getSuperclass();
         }
      }

      return null;
   }

   private static int getGuiTop(Screen screen) {
      try {
         Field f = findField(screen.getClass(), "guiTop");
         if (f != null) {
            f.setAccessible(true);
            return f.getInt(screen);
         }
      } catch (Throwable var3) {
      }

      if (screen instanceof AbstractContainerScreen<?> acs) {
         return acs.getGuiTop();
      } else {
         try {
            Field f = screen.getClass().getField("topPos");
            return f.getInt(screen);
         } catch (Throwable var6) {
            try {
               Field f = screen.getClass().getField("guiTop");
               return f.getInt(screen);
            } catch (Throwable var5) {
               for (Class<?> c = screen.getClass(); c != null; c = c.getSuperclass()) {
                  try {
                     Field f = c.getDeclaredField("topPos");
                     f.setAccessible(true);
                     return f.getInt(screen);
                  } catch (Throwable ignored) {
                  }
               }

               return 0;
            }
         }
      }
   }

   public static void reloadIfOpen() {
      if (activePanel != null) {
         activePanel.reload();
      }
   }
}
