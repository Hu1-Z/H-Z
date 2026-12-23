package com.github.franckyi.guapi.api;

import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TreeView;
import com.github.franckyi.guapi.api.node.builder.ButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.CheckBoxBuilder;
import com.github.franckyi.guapi.api.node.builder.EnumButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.HBoxBuilder;
import com.github.franckyi.guapi.api.node.builder.ImageViewBuilder;
import com.github.franckyi.guapi.api.node.builder.ItemViewBuilder;
import com.github.franckyi.guapi.api.node.builder.LabelBuilder;
import com.github.franckyi.guapi.api.node.builder.ListViewBuilder;
import com.github.franckyi.guapi.api.node.builder.SceneBuilder;
import com.github.franckyi.guapi.api.node.builder.SliderBuilder;
import com.github.franckyi.guapi.api.node.builder.SpriteViewBuilder;
import com.github.franckyi.guapi.api.node.builder.TextAreaBuilder;
import com.github.franckyi.guapi.api.node.builder.TextFieldBuilder;
import com.github.franckyi.guapi.api.node.builder.TexturedButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.TexturedToggleButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.ToggleButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.TreeViewBuilder;
import com.github.franckyi.guapi.api.node.builder.VBoxBuilder;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public interface NodeFactory {
   ButtonBuilder createButton();

   ButtonBuilder createButton(String var1);

   ButtonBuilder createButton(Component var1);

   ButtonBuilder createButton(Consumer<ButtonBuilder> var1);

   CheckBoxBuilder createCheckBox();

   CheckBoxBuilder createCheckBox(String var1);

   CheckBoxBuilder createCheckBox(Component var1);

   CheckBoxBuilder createCheckBox(Consumer<CheckBoxBuilder> var1);

   <E> EnumButtonBuilder<E> createEnumButton();

   <E> EnumButtonBuilder<E> createEnumButton(E[] var1);

   <E> EnumButtonBuilder<E> createEnumButton(Collection<? extends E> var1);

   <E> EnumButtonBuilder<E> createEnumButton(E[] var1, E var2);

   <E> EnumButtonBuilder<E> createEnumButton(Collection<? extends E> var1, E var2);

   <E> EnumButtonBuilder<E> createEnumButton(Consumer<EnumButtonBuilder<E>> var1);

   <E extends Enum<E>> EnumButtonBuilder<E> createEnumButton(E var1);

   HBoxBuilder createHBox();

   HBoxBuilder createHBox(int var1);

   HBoxBuilder createHBox(Node... var1);

   HBoxBuilder createHBox(Collection<? extends Node> var1);

   HBoxBuilder createHBox(int var1, Node... var2);

   HBoxBuilder createHBox(int var1, Collection<? extends Node> var2);

   HBoxBuilder createHBox(Consumer<HBoxBuilder> var1);

   ImageViewBuilder createImageView(ResourceLocation var1);

   ImageViewBuilder createImageView(ResourceLocation var1, int var2, int var3);

   ImageViewBuilder createImageView(ResourceLocation var1, Consumer<ImageViewBuilder> var2);

   ItemViewBuilder createItemView();

   ItemViewBuilder createItemView(ItemStack var1);

   ItemViewBuilder createItemView(Consumer<ItemViewBuilder> var1);

   LabelBuilder createLabel();

   LabelBuilder createLabel(String var1);

   LabelBuilder createLabel(Component var1);

   LabelBuilder createLabel(String var1, boolean var2);

   LabelBuilder createLabel(Component var1, boolean var2);

   LabelBuilder createLabel(Consumer<LabelBuilder> var1);

   <E> ListViewBuilder<E> createListView(Class<E> var1);

   <E> ListViewBuilder<E> createListView(Class<E> var1, int var2);

   <E> ListViewBuilder<E> createListView(int var1, Collection<? extends E> var2);

   <E> ListViewBuilder<E> createListView(Class<E> var1, Consumer<ListViewBuilder<E>> var2);

   SliderBuilder createSlider();

   SliderBuilder createSlider(double var1);

   SliderBuilder createSlider(double var1, double var3, double var5);

   SliderBuilder createSlider(double var1, double var3, double var5, double var7);

   SpriteViewBuilder createSpriteView();

   SpriteViewBuilder createSpriteView(Supplier<TextureAtlasSprite> var1);

   SpriteViewBuilder createSpriteView(Supplier<TextureAtlasSprite> var1, int var2, int var3);

   TextFieldBuilder createTextField();

   TextFieldBuilder createTextField(String var1);

   TextFieldBuilder createTextField(String var1, String var2);

   TextFieldBuilder createTextField(Component var1, String var2);

   TextFieldBuilder createTextField(Consumer<TextFieldBuilder> var1);

   TextAreaBuilder createTextArea();

   TextAreaBuilder createTextArea(String var1);

   TextAreaBuilder createTextArea(String var1, String var2);

   TextAreaBuilder createTextArea(Component var1, String var2);

   TextAreaBuilder createTextArea(Consumer<TextAreaBuilder> var1);

   TexturedButtonBuilder createTexturedButton(ResourceLocation var1, boolean var2);

   TexturedButtonBuilder createTexturedButton(ResourceLocation var1, int var2, int var3, boolean var4);

   TexturedButtonBuilder createTexturedButton(ResourceLocation var1, boolean var2, Consumer<TexturedButtonBuilder> var3);

   TexturedToggleButtonBuilder createTexturedToggleButton(ResourceLocation var1, boolean var2);

   TexturedToggleButtonBuilder createTexturedToggleButton(ResourceLocation var1, int var2, int var3, boolean var4);

   TexturedToggleButtonBuilder createTexturedToggleButton(ResourceLocation var1, boolean var2, Consumer<TexturedToggleButtonBuilder> var3);

   ToggleButtonBuilder createToggleButton();

   ToggleButtonBuilder createToggleButton(String var1);

   ToggleButtonBuilder createToggleButton(Component var1);

   ToggleButtonBuilder createToggleButton(Consumer<ToggleButtonBuilder> var1);

   <E extends TreeView.TreeItem<E>> TreeViewBuilder<E> createTreeView(Class<E> var1);

   <E extends TreeView.TreeItem<E>> TreeViewBuilder<E> createTreeView(Class<E> var1, int var2);

   <E extends TreeView.TreeItem<E>> TreeViewBuilder<E> createTreeView(int var1, E var2);

   <E extends TreeView.TreeItem<E>> TreeViewBuilder<E> createTreeView(Class<E> var1, Consumer<TreeViewBuilder<E>> var2);

   VBoxBuilder createVBox();

   VBoxBuilder createVBox(int var1);

   VBoxBuilder createVBox(Node... var1);

   VBoxBuilder createVBox(Collection<? extends Node> var1);

   VBoxBuilder createVBox(int var1, Collection<? extends Node> var2);

   VBoxBuilder createVBox(int var1, Node... var2);

   VBoxBuilder createVBox(Consumer<VBoxBuilder> var1);

   SceneBuilder createScene();

   SceneBuilder createScene(Node var1);

   SceneBuilder createScene(Node var1, boolean var2);

   SceneBuilder createScene(Node var1, boolean var2, boolean var3);

   SceneBuilder createScene(Consumer<SceneBuilder> var1);
}
