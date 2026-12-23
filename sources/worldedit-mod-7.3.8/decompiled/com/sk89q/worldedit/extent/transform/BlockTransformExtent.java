package com.sk89q.worldedit.extent.transform;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.extent.AbstractDelegateExtent;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.math.transform.AffineTransform;
import com.sk89q.worldedit.math.transform.Transform;
import com.sk89q.worldedit.registry.state.BooleanProperty;
import com.sk89q.worldedit.registry.state.DirectionalProperty;
import com.sk89q.worldedit.registry.state.EnumProperty;
import com.sk89q.worldedit.registry.state.IntegerProperty;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.Direction;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockStateHolder;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import javax.annotation.Nullable;

public class BlockTransformExtent extends AbstractDelegateExtent {
   private final Transform transform;
   private static final Set<String> directionNames = Sets.newHashSet(new String[]{"north", "south", "east", "west"});

   public BlockTransformExtent(Extent extent, Transform transform) {
      super(extent);
      Preconditions.checkNotNull(transform);
      this.transform = transform;
   }

   public Transform getTransform() {
      return this.transform;
   }

   private <T extends BlockStateHolder<T>> T transformBlock(T block, boolean reverse) {
      return transform(block, reverse ? this.transform.inverse() : this.transform);
   }

   @Override
   public BlockState getBlock(BlockVector3 position) {
      return this.transformBlock(super.getBlock(position), false);
   }

   @Override
   public BaseBlock getFullBlock(BlockVector3 position) {
      return this.transformBlock(super.getFullBlock(position), false);
   }

   @Override
   public <B extends BlockStateHolder<B>> boolean setBlock(BlockVector3 location, B block) throws WorldEditException {
      return super.setBlock(location, this.transformBlock(block, true));
   }

   public static <B extends BlockStateHolder<B>> B transform(B block, Transform transform) {
      Preconditions.checkNotNull(block);
      Preconditions.checkNotNull(transform);
      if (transform.isIdentity()) {
         return block;
      }

      B result = block;
      List<? extends Property<?>> properties = block.getBlockType().getProperties();

      for (Property<?> property : properties) {
         if (property instanceof DirectionalProperty dirProp) {
            Direction value = result.getState((Property<Direction>)property);
            if (value != null) {
               Vector3 newValue = getNewStateValue(dirProp.getValues(), transform, value.toVector());
               if (newValue != null) {
                  result = result.with(dirProp, Direction.findClosest(newValue, Direction.Flag.ALL));
               }
            }
         } else if (property instanceof EnumProperty enumProp) {
            if (property.getName().equals("axis")) {
               Direction value = switch ((String)result.getState(property)) {
                  case "x" -> Direction.EAST;
                  case "y" -> Direction.UP;
                  case "z" -> Direction.NORTH;
                  default -> null;
               };
               if (value != null) {
                  Vector3 newValue = getNewStateValue(Direction.valuesOf(Direction.Flag.UPRIGHT | Direction.Flag.CARDINAL), transform, value.toVector());
                  if (newValue != null) {
                     Direction newDir = Direction.findClosest(newValue, Direction.Flag.UPRIGHT | Direction.Flag.CARDINAL);

                     String axis = switch (newDir) {
                        case NORTH, SOUTH -> "z";
                        case EAST, WEST -> "x";
                        case UP, DOWN -> "y";
                        default -> null;
                     };
                     if (axis != null) {
                        result = result.with(enumProp, axis);
                     }
                  }
               }
            } else if (property.getName().equals("type") && transform instanceof AffineTransform affineTransform) {
               if (affineTransform.isHorizontalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "left" -> "right";
                     case "right" -> "left";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }

               if (affineTransform.isVerticalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "bottom" -> "top";
                     case "top" -> "bottom";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }
            } else if (property.getName().equals("half") && transform instanceof AffineTransform affineTransform) {
               if (affineTransform.isVerticalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "bottom" -> "top";
                     case "top" -> "bottom";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }
            } else if (property.getName().equals("shape") && transform instanceof AffineTransform affineTransform) {
               if (affineTransform.isHorizontalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "outer_left" -> "outer_right";
                     case "outer_right" -> "outer_left";
                     case "inner_left" -> "inner_right";
                     case "inner_right" -> "inner_left";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }
            } else if (property.getName().equals("orientation") && transform instanceof AffineTransform affineTransform) {
               if (affineTransform.isHorizontalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "north_up" -> "south_up";
                     case "south_up" -> "north_up";
                     case "east_up" -> "west_up";
                     case "west_up" -> "east_up";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }

               if (affineTransform.isVerticalFlip()) {
                  String value = result.getState((Property<String>)property);

                  String newValue = switch (value) {
                     case "down_east" -> "up_east";
                     case "down_north" -> "up_north";
                     case "down_south" -> "up_south";
                     case "down_west" -> "up_west";
                     case "up_east" -> "down_east";
                     case "up_north" -> "down_north";
                     case "up_south" -> "down_south";
                     case "up_west" -> "down_west";
                     default -> null;
                  };
                  if (newValue != null && enumProp.getValues().contains(newValue)) {
                     result = result.with(enumProp, newValue);
                  }
               }
            }
         } else if (property instanceof IntegerProperty intProp && property.getName().equals("rotation") && intProp.getValues().size() == 16) {
            Optional<Direction> direction = Direction.fromRotationIndex(result.getState(intProp));
            int horizontalFlags = Direction.Flag.CARDINAL | Direction.Flag.ORDINAL | Direction.Flag.SECONDARY_ORDINAL;
            if (direction.isPresent()) {
               Vector3 vec = getNewStateValue(Direction.valuesOf(horizontalFlags), transform, direction.get().toVector());
               if (vec != null) {
                  OptionalInt newRotation = Direction.findClosest(vec, horizontalFlags).toRotationIndex();
                  if (newRotation.isPresent()) {
                     result = result.with(intProp, newRotation.getAsInt());
                  }
               }
            }
         }
      }

      Map<String, Object> directionalProperties = new HashMap<>();

      for (Property<?> prop : properties) {
         if (directionNames.contains(prop.getName())) {
            Object state = result.getState(prop);
            if (prop instanceof BooleanProperty && (Boolean)state || prop instanceof EnumProperty && !state.toString().equals("none")) {
               String origProp = prop.getName().toUpperCase(Locale.ROOT);
               Direction dir = Direction.valueOf(origProp);
               Direction closest = Direction.findClosest(transform.apply(dir.toVector()), Direction.Flag.CARDINAL);
               if (closest != null) {
                  String closestProp = closest.name().toLowerCase(Locale.ROOT);
                  if (prop instanceof BooleanProperty) {
                     result = ((BlockStateHolder<B>)result).with(prop, Boolean.FALSE);
                     directionalProperties.put(closestProp, Boolean.TRUE);
                  } else {
                     if (prop.getValues().contains("none")) {
                        Property<Object> propAsObj = (Property<Object>)prop;
                        result = result.with(propAsObj, "none");
                     }

                     directionalProperties.put(closestProp, state);
                  }
               }
            }
         }
      }

      if (!directionalProperties.isEmpty()) {
         for (String directionName : directionNames) {
            Property<Object> dirProp = block.getBlockType().getProperty(directionName);
            result = result.with(dirProp, directionalProperties.get(directionName));
         }
      }

      return result;
   }

   @Nullable
   private static Vector3 getNewStateValue(List<Direction> allowedStates, Transform transform, Vector3 oldDirection) {
      Vector3 newDirection = transform.apply(oldDirection).subtract(transform.apply(Vector3.ZERO)).normalize();
      Vector3 newValue = null;
      double closest = -2.0;
      boolean found = false;

      for (Direction v : allowedStates) {
         double dot = v.toVector().normalize().dot(newDirection);
         if (dot >= closest) {
            closest = dot;
            newValue = v.toVector();
            found = true;
         }
      }

      return found ? newValue : null;
   }
}
