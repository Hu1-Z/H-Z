package net.conczin.immersive_furniture.client.model;

import com.mojang.datafixers.util.Either;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationEditorScreen;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.TransparencyType;
import net.conczin.immersive_furniture.utils.ScopedLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.BlockModel.GuiLight;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3i;

public class FurnitureModelFactory {
   private final boolean inEditor;
   private final FurnitureData data;
   private final Set<Integer> solidStates;
   private final Map<Integer, Map<FurnitureData.Element, Map<Direction, BlockElementFace>>> faces = new HashMap<>();
   private final List<FurnitureData.Element> elements = new LinkedList<>();
   private final FurnitureGeometryAnalyzer geometry;
   private final FurnitureFaceTextureBaker faceTextureBaker;
   private final Map<String, Either<Material, String>> textures = new HashMap<>();
   private final Map<FurnitureData.Element, Integer> elementToIndex = new HashMap<>();
   private final Map<Integer, FurnitureData.Element> indexToElement = new HashMap<>();
   private int zFightingCounter = 0;

   private FurnitureModelFactory(FurnitureData data, DynamicAtlas atlas, boolean storeTextures) {
      this.inEditor = Minecraft.getInstance().screen instanceof ArtisansWorkstationEditorScreen;
      this.data = data;
      this.solidStates = data.getUniqueSolidStates();
      this.splitSprites();
      this.geometry = new FurnitureGeometryAnalyzer(this.elements, data.size);
      this.faceTextureBaker = new FurnitureFaceTextureBaker(atlas, this.inEditor, storeTextures, this.elements);
      this.textures.put("0", Either.left(new Material(InventoryMenu.BLOCK_ATLAS, Common.locate("block/furniture"))));

      for (FurnitureData.Element element : this.elements) {
         if (element.type == FurnitureData.ElementType.SPRITE) {
            this.textures.put(element.sprite.sprite.toString(), Either.left(new Material(InventoryMenu.BLOCK_ATLAS, element.sprite.sprite)));
         }
      }

      for (int state : this.solidStates) {
         Map<FurnitureData.Element, Map<Direction, BlockElementFace>> stateFaces = new HashMap<>();

         for (FurnitureData.Element element : this.elements) {
            if (FurnitureGeometryAnalyzer.hasFaces(element) && element.isMasked(state)) {
               stateFaces.put(element, this.getFaces(element, state));
            }
         }

         this.faces.put(state, stateFaces);
      }
   }

   private BlockElementFace getFace(FurnitureData.Element element, Direction direction, int state) {
      return this.geometry.isFaceFullyContained(element, direction, state)
         ? null
         : this.faceTextureBaker.bake(element, direction, state, this.geometry.getCullDirection(element, direction), this.elementToIndex.get(element));
   }

   private BlockElement getElement(FurnitureData.Element element, int state) {
      Vector3f from = new Vector3f(element.from);
      Vector3f to = new Vector3f(element.to);
      Map<FurnitureData.Element, Map<Direction, BlockElementFace>> stateFaces = this.faces.get(state);
      Map<Direction, BlockElementFace> elementFaces = stateFaces.getOrDefault(element, Collections.emptyMap());
      if (!this.inEditor && this.geometry.mightZFight(element, elementFaces, stateFaces)) {
         this.zFightingCounter++;
         float offset = 0.01F * (this.zFightingCounter % 7);
         from.sub(offset, offset, offset);
         to.add(offset, offset, offset);
      }

      BlockElementRotation rotation = ClientModelUtils.toBlockElementRotation(element.getRotation());
      return new BlockElement(from, to, elementFaces, rotation, true);
   }

   private Map<Direction, BlockElementFace> getFaces(FurnitureData.Element element, int state) {
      if (element.type == FurnitureData.ElementType.SPRITE) {
         TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
         TextureAtlasSprite sprite = atlas.getSprite(element.sprite.sprite);
         return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())
            ? Map.of()
            : Map.of(Direction.NORTH, this.getSpriteFace(element, true), Direction.SOUTH, this.getSpriteFace(element, false));
      }

      Map<Direction, BlockElementFace> elementFaces = new EnumMap<>(Direction.class);

      for (Direction direction : Direction.values()) {
         BlockElementFace face = this.getFace(element, direction, state);
         if (face != null) {
            elementFaces.put(direction, face);
         }
      }

      return elementFaces;
   }

   private BlockElementFace getSpriteFace(FurnitureData.Element element, boolean front) {
      Vector3i size = element.getSize();
      boolean reversed = front == element.sprite.mirrored;
      return new BlockElementFace(
         null,
         this.elementToIndex.get(element),
         element.sprite.sprite.toString(),
         new BlockFaceUV(
            new float[]{reversed ? size.x / element.sprite.size : 0.0F, 0.0F, reversed ? 0.0F : size.x / element.sprite.size, size.y / element.sprite.size},
            front ? element.sprite.rotation : (360 - element.sprite.rotation) % 360
         )
      );
   }

   private BlockModel getModel(TransparencyType type, int state) {
      return new BlockModel(
         null,
         this.elements
            .stream()
            .filter(FurnitureGeometryAnalyzer::hasFaces)
            .filter(e -> e.isMasked(state))
            .filter(e -> type == null || this.getTransparencyType(e) == type)
            .map(e -> this.getElement(e, state))
            .toList(),
         this.textures,
         false,
         GuiLight.SIDE,
         this.getTransforms(),
         List.of()
      );
   }

   private Map<Integer, BlockModel> getModels(TransparencyType type) {
      Map<Integer, BlockModel> models = new HashMap<>();

      for (Integer state : this.solidStates) {
         models.put(state, this.getModel(type, state));
      }

      return models;
   }

   private void splitSprites() {
      int index = 0;

      for (FurnitureData.Element element : this.data.elements) {
         if (element.type == FurnitureData.ElementType.SPRITE && element.sprite.tiled) {
            Vector3i size = element.getSize();
            int px = Math.round(16.0F * element.sprite.size);

            for (int x = 0; x < size.x; x += px) {
               for (int y = 0; y < size.y; y += px) {
                  FurnitureData.Element tiledElement = new FurnitureData.Element(element);
                  float w = Math.min(size.x - x, px);
                  float h = Math.min(size.y - y, px);
                  tiledElement.from.add(x, y, 0.0F);
                  tiledElement.to = new Vector3f(tiledElement.from).add(w, h, 0.0F);
                  Vector3f east = element.getGlobalDirectionNormal(Direction.EAST);
                  Vector3f up = element.getGlobalDirectionNormal(Direction.DOWN);
                  float hx = x + w / 2.0F - size.x / 2.0F;
                  float hy = y + h / 2.0F - size.y / 2.0F;
                  Vector3f offset = new Vector3f(east.x * hx + up.x * hy, east.y * hx + up.y * hy, east.z * hx + up.z * hy);
                  offset.add(element.getCenter().sub(tiledElement.getCenter()));
                  tiledElement.from.add(offset);
                  tiledElement.to.add(offset);
                  this.elements.add(tiledElement);
                  this.elementToIndex.put(tiledElement, index);
               }
            }
         } else if (element.type != FurnitureData.ElementType.SPRITE || !element.sprite.item) {
            this.elements.add(element);
            this.elementToIndex.put(element, index);
         }

         this.indexToElement.put(index, element);
         index++;
      }
   }

   private TransparencyType getTransparencyType(FurnitureData.Element e) {
      return e.type == FurnitureData.ElementType.SPRITE ? TransparencyManager.fromSprite(e) : e.material.transparency;
   }

   private ItemTransforms getTransforms() {
      float scale = (float)(1.0 / (Math.max(16.0, this.data.getSize()) / 16.0));
      float sqrtScale = (float)Math.sqrt(scale);
      Vector3f o = new Vector3f(0.5F - this.data.size.x / 2.0F, 0.5F - this.data.size.y / 2.0F, 0.5F - this.data.size.z / 2.0F);
      return new ItemTransforms(
         this.getItemTransform(o, 75.0F, 225.0F, 0.0F, 0.0F, 2.5F, 0.0F, 0.375F * sqrtScale),
         this.getItemTransform(o, 75.0F, 45.0F, 0.0F, 0.0F, 2.5F, 0.0F, 0.375F * sqrtScale),
         this.getItemTransform(o, 0.0F, 225.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4F * sqrtScale),
         this.getItemTransform(o, 0.0F, 45.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4F * sqrtScale),
         this.getItemTransform(o, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F),
         this.getItemTransform(o, 30.0F, 225.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.625F * scale),
         this.getItemTransform(o, 0.0F, 0.0F, 0.0F, 0.0F, 3.0F, 0.0F, 0.25F * sqrtScale),
         this.getItemTransform(o, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5F * scale)
      );
   }

   private ItemTransform getItemTransform(Vector3f offset, float rotX, float rotY, float rotZ, float x, float y, float z, float scale) {
      Vector3f offsetScaled = new Vector3f(offset).mul(scale);
      Quaternionf rotation = new Quaternionf().rotateXYZ((float)Math.toRadians(rotX), (float)Math.toRadians(rotY), (float)Math.toRadians(rotZ));
      offsetScaled.rotate(rotation);
      return new ItemTransform(new Vector3f(rotX, rotY, rotZ), offsetScaled.add(x / 16.0F, y / 16.0F, z / 16.0F), new Vector3f(scale));
   }

   public static CompositeBlockModel getModel(FurnitureData data, DynamicAtlas atlas) {
      return getModel(data, atlas, false);
   }

   public static void bakeMissingTextures(FurnitureData data) {
      try (ScopedLock.Guard ignored = DynamicAtlas.SCRATCH.bakeLock.acquire()) {
         DynamicAtlas.SCRATCH.clear();
         getModel(data, DynamicAtlas.SCRATCH, true);
      }
   }

   private static CompositeBlockModel getModel(FurnitureData data, DynamicAtlas atlas, boolean storeTextures) {
      FurnitureModelFactory factory = new FurnitureModelFactory(data, atlas, storeTextures);
      CompositeBlockModel composite = new CompositeBlockModel(factory.indexToElement);
      composite.addModel(RenderType.solid(), factory.getModels(TransparencyType.SOLID));
      composite.addModel(RenderType.cutout(), factory.getModels(TransparencyType.CUTOUT));
      composite.addModel(RenderType.cutoutMipped(), factory.getModels(TransparencyType.CUTOUT_MIPPED));
      composite.addModel(RenderType.translucent(), factory.getModels(TransparencyType.TRANSLUCENT));
      return composite;
   }
}
