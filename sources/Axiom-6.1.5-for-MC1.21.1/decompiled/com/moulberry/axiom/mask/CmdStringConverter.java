package com.moulberry.axiom.mask;

import com.mojang.datafixers.util.Pair;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.BlockList;
import com.moulberry.axiom.editor.widgets.BlockConditionWidget;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.mask.antlr.MaskBaseVisitor;
import com.moulberry.axiom.mask.antlr.MaskLexer;
import com.moulberry.axiom.mask.antlr.MaskParser;
import com.moulberry.axiom.mask.elements.AllMaskElement;
import com.moulberry.axiom.mask.elements.AngleMaskElement;
import com.moulberry.axiom.mask.elements.AnyMaskElement;
import com.moulberry.axiom.mask.elements.BiomeConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockAboveConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockAdjacentConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockBelowConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockNearConditionMaskElement;
import com.moulberry.axiom.mask.elements.BlockNeighborConditionMaskElement;
import com.moulberry.axiom.mask.elements.BothMaskElement;
import com.moulberry.axiom.mask.elements.CanSeeSkyMaskElement;
import com.moulberry.axiom.mask.elements.CoordMaskElement;
import com.moulberry.axiom.mask.elements.EitherMaskElement;
import com.moulberry.axiom.mask.elements.GenericBlockConditionMaskElement;
import com.moulberry.axiom.mask.elements.GenericSingleMaskElement;
import com.moulberry.axiom.mask.elements.NotMaskElement;
import com.moulberry.axiom.mask.elements.OffsetMaskElement;
import com.moulberry.axiom.mask.elements.SelectedMaskElement;
import com.moulberry.axiom.mask.elements.SurfaceMaskElement;
import com.moulberry.axiom.utils.BooleanWrapper;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.tag.client.v1.ClientTags;
import net.minecraft.class_151;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2378;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_6862;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_6880.class_6883;
import net.minecraft.class_6885.class_6888;
import org.antlr.axiom.v4.runtime.ANTLRErrorListener;
import org.antlr.axiom.v4.runtime.CharStreams;
import org.antlr.axiom.v4.runtime.CommonTokenStream;
import org.antlr.axiom.v4.runtime.DefaultErrorStrategy;
import org.antlr.axiom.v4.runtime.InputMismatchException;
import org.antlr.axiom.v4.runtime.Parser;
import org.antlr.axiom.v4.runtime.ParserRuleContext;
import org.antlr.axiom.v4.runtime.RecognitionException;
import org.antlr.axiom.v4.runtime.Recognizer;
import org.antlr.axiom.v4.runtime.Token;
import org.antlr.axiom.v4.runtime.atn.ATNConfigSet;
import org.antlr.axiom.v4.runtime.dfa.DFA;
import org.antlr.axiom.v4.runtime.misc.IntervalSet;

public class CmdStringConverter {
   public static MaskElement fromCmdString(String string) throws CmdStringConverter.CmdStringParseException {
      string = string.toLowerCase(Locale.ROOT);
      MaskLexer lexer = new MaskLexer(CharStreams.fromString(string));
      lexer.removeErrorListeners();
      MaskParser parser = new MaskParser(new CommonTokenStream(lexer));
      MaskBaseVisitor<MaskElement> visitor = new MaskBaseVisitor<MaskElement>() {
         public MaskElement visitMask(MaskParser.MaskContext ctx) {
            return ctx.maskElement().accept(this);
         }

         public MaskElement visitMaskElementNot(MaskParser.MaskElementNotContext ctx) {
            MaskElement inner = ctx.maskElement().accept(this);
            return inner == null ? null : new NotMaskElement(inner);
         }

         public MaskElement visitMaskElementParen(MaskParser.MaskElementParenContext ctx) {
            return ctx.maskElement().accept(this);
         }

         public MaskElement visitMaskElementSingle(MaskParser.MaskElementSingleContext ctx) {
            return switch (ctx.single().getText()) {
               case "selected" -> new SelectedMaskElement();
               case "sky" -> new CanSeeSkyMaskElement();
               case "surface" -> new SurfaceMaskElement();
               default -> throw new FaultyImplementationError();
            };
         }

         public MaskElement visitMaskElementOr(MaskParser.MaskElementOrContext ctx) {
            MaskElement left = ctx.maskElement(0).accept(this);
            MaskElement right = ctx.maskElement(1).accept(this);
            if (left == null) {
               return right;
            } else {
               return right == null ? left : new EitherMaskElement(left, right);
            }
         }

         public MaskElement visitMaskElementAnd(MaskParser.MaskElementAndContext ctx) {
            MaskElement left = ctx.maskElement(0).accept(this);
            MaskElement right = ctx.maskElement(1).accept(this);
            if (left == null) {
               return right;
            } else {
               return right == null ? left : new BothMaskElement(left, right);
            }
         }

         public MaskElement visitMaskElementCmpBiome(MaskParser.MaskElementCmpBiomeContext ctx) {
            MaskParser.CmpBiomeContext cmpBiomeContext = ctx.cmpBiome();
            MaskParser.MultiBiomeMatchContext multiBiomeMatchContext = ctx.multiBiomeMatch();
            if (cmpBiomeContext != null && multiBiomeMatchContext != null) {
               List<MaskElement> any = new ArrayList<>();

               for (MaskParser.IdentifierContext biomeMatch : multiBiomeMatchContext.identifier()) {
                  class_6880<class_1959> biome = CmdStringConverter.parseBiome(biomeMatch.getText(), biomeMatch.start.getStartIndex());
                  any.add(new BiomeConditionMaskElement((class_5321<class_1959>)biome.method_40230().get()));
               }

               if (ctx.cmp.getType() == 38) {
                  return new AnyMaskElement(any.toArray(new MaskElement[0]));
               } else if (ctx.cmp.getType() == 43) {
                  return new NotMaskElement(new AnyMaskElement(any.toArray(new MaskElement[0])));
               } else {
                  throw new FaultyImplementationError();
               }
            } else {
               return null;
            }
         }

         public MaskElement visitMaskElementCmpBlock(MaskParser.MaskElementCmpBlockContext ctx) {
            MaskParser.CmpBlockContext cmpBlockContext = ctx.cmpBlock();
            MaskParser.MultiBlockMatchContext multiBlockMatchContext = ctx.multiBlockMatch();
            if (cmpBlockContext != null && multiBlockMatchContext != null) {
               MaskParser.NearContext nearContext = cmpBlockContext.near();
               String text = cmpBlockContext.getText();
               List<MaskElement> any = new ArrayList<>();

               for (MaskParser.BlockMatchContext blockMatch : multiBlockMatchContext.blockMatch()) {
                  BlockConditionWidget.BlockConditionState condition = CmdStringConverter.parseBlockCondition(
                     blockMatch.getText(), blockMatch.start.getStartIndex()
                  );
                  if (nearContext != null) {
                     MaskParser.NumericContext numeric = nearContext.numeric();
                     int radius = numeric == null ? 1 : numeric.accept(new NumericVisitor());
                     any.add(new BlockNearConditionMaskElement(condition.createCondition(), List.of(condition), radius));
                  } else {
                     switch (text) {
                        case "block":
                           any.add(new BlockConditionMaskElement(condition.createCondition(), List.of(condition)));
                           break;
                        case "above":
                           any.add(new BlockAboveConditionMaskElement(condition.createCondition(), List.of(condition)));
                           break;
                        case "below":
                           any.add(new BlockBelowConditionMaskElement(condition.createCondition(), List.of(condition)));
                           break;
                        case "neighbor":
                           any.add(new BlockNeighborConditionMaskElement(condition.createCondition(), List.of(condition)));
                           break;
                        case "adjacent":
                           any.add(new BlockAdjacentConditionMaskElement(condition.createCondition(), List.of(condition)));
                           break;
                        default:
                           throw new FaultyImplementationError();
                     }
                  }
               }

               if (ctx.cmp.getType() == 38) {
                  return new AnyMaskElement(any.toArray(new MaskElement[0]));
               } else if (ctx.cmp.getType() == 43) {
                  return new NotMaskElement(new AnyMaskElement(any.toArray(new MaskElement[0])));
               } else {
                  throw new FaultyImplementationError();
               }
            } else {
               return null;
            }
         }

         public MaskElement visitMaskElementCmpNumeric(MaskParser.MaskElementCmpNumericContext ctx) {
            int value = ctx.numeric().accept(new NumericVisitor());

            int comparison = switch (ctx.cmp.getType()) {
               case 38 -> 0;
               case 39 -> 2;
               case 40 -> 4;
               case 41 -> 3;
               case 42 -> 5;
               case 43 -> 1;
               default -> throw new FaultyImplementationError();
            };

            return switch (ctx.cmpNumeric().getText()) {
               case "x" -> new CoordMaskElement(class_2351.field_11048, value, comparison);
               case "y" -> new CoordMaskElement(class_2351.field_11052, value, comparison);
               case "z" -> new CoordMaskElement(class_2351.field_11051, value, comparison);
               case "angle" -> new AngleMaskElement(value, comparison);
               default -> throw new FaultyImplementationError();
            };
         }

         public MaskElement visitMaskElementOffset(MaskParser.MaskElementOffsetContext ctx) {
            int offsetX = ctx.numeric(0).accept(new NumericVisitor());
            int offsetY = ctx.numeric(1).accept(new NumericVisitor());
            int offsetZ = ctx.numeric(2).accept(new NumericVisitor());
            MaskElement inner = ctx.maskElement().accept(this);
            return inner == null ? null : new OffsetMaskElement(inner, offsetX, offsetY, offsetZ);
         }
      };
      parser.setErrorHandler(
         new DefaultErrorStrategy() {
            @Override
            protected void reportInputMismatch(Parser recognizer, InputMismatchException e) {
               ParserRuleContext context = recognizer.getRuleContext();
               if (context.getChildCount() == 0) {
                  String friendlyName = switch (context.getRuleIndex()) {
                     case 0, 1 -> "mask name";
                     case 2 -> "biome";
                     case 3 -> "block or block tag";
                     default -> null;
                     case 11 -> "number";
                  };
                  if (friendlyName != null) {
                     String msg = "expected " + friendlyName;
                     if (e.getOffendingToken().getType() != -1) {
                        msg = msg + ", got " + this.getTokenErrorDisplay(e.getOffendingToken());
                     }

                     recognizer.notifyErrorListeners(e.getOffendingToken(), msg, e);
                     return;
                  }
               }

               IntervalSet expectedTokens = e.getExpectedTokens();
               String msg;
               if (e.getOffendingToken().getType() == -1) {
                  msg = "expected " + expectedTokens.toString(recognizer.getVocabulary()).replace("EQUALS", "'='");
               } else {
                  msg = "mismatched input "
                     + this.getTokenErrorDisplay(e.getOffendingToken())
                     + " expected "
                     + expectedTokens.toString(recognizer.getVocabulary()).replace("EQUALS", "'='");
               }

               recognizer.notifyErrorListeners(e.getOffendingToken(), msg, e);
            }
         }
      );
      parser.removeErrorListeners();
      parser.addErrorListener(new ANTLRErrorListener() {
         @Override
         public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
            String symbolStr;
            int start;
            if (offendingSymbol instanceof Token token) {
               symbolStr = token.getText();
               start = token.getStartIndex();
            } else {
               symbolStr = offendingSymbol.toString();
               start = charPositionInLine;
            }

            throw new CmdStringConverter.CmdStringParseException(start, start + symbolStr.length() + 1, msg);
         }

         @Override
         public void reportAmbiguity(Parser recognizer, DFA dfa, int startIndex, int stopIndex, boolean exact, BitSet ambigAlts, ATNConfigSet configs) {
         }

         @Override
         public void reportAttemptingFullContext(Parser recognizer, DFA dfa, int startIndex, int stopIndex, BitSet conflictingAlts, ATNConfigSet configs) {
         }

         @Override
         public void reportContextSensitivity(Parser recognizer, DFA dfa, int startIndex, int stopIndex, int prediction, ATNConfigSet configs) {
         }
      });
      MaskElement maskElement = visitor.visit(parser.mask());
      if (maskElement != null) {
         return maskElement;
      } else {
         throw new CmdStringConverter.CmdStringParseException(0, string.length(), "Unknown Error");
      }
   }

   private static class_6880<class_1959> parseBiome(String biomeStr, int start) {
      class_2960 resource;
      try {
         resource = class_2960.method_60654(biomeStr);
      } catch (class_151 e) {
         throw new CmdStringConverter.CmdStringParseException(start, start + biomeStr.length() + 1, "not a valid resource location");
      }

      class_2378<class_1959> registry = (class_2378<class_1959>)class_310.method_1551().method_1562().method_29091().method_33310(class_7924.field_41236).get();
      Optional<class_6883<class_1959>> biomeOpt = registry.method_40264(class_5321.method_29179(class_7924.field_41236, resource));
      if (biomeOpt.isEmpty()) {
         throw new CmdStringConverter.CmdStringParseException(start, start + biomeStr.length() + 1, "unknown biome");
      } else {
         return (class_6880<class_1959>)biomeOpt.get();
      }
   }

   private static BlockConditionWidget.BlockConditionState parseBlockCondition(String blockStr, int start) {
      if (blockStr.startsWith("#")) {
         blockStr = blockStr.substring("#".length());

         class_2960 resource;
         try {
            resource = class_2960.method_60654(blockStr);
         } catch (class_151 e) {
            throw new CmdStringConverter.CmdStringParseException(start, start + blockStr.length() + 1, "not a valid resource location");
         }

         class_6862<class_2248> tagKey = class_6862.method_40092(class_7924.field_41254, resource);
         Optional<class_6888<class_2248>> tagOpt = class_7923.field_41175.method_40266(tagKey);
         if (tagOpt.isPresent()) {
            class_6888<class_2248> tag = tagOpt.get();
            BlockList.MinecraftOrCustomTagSet tagSet = new BlockList.MinecraftOrCustomTagSet(resource, tag, null);
            return new BlockConditionWidget.BlockConditionState(null, null, tagSet);
         }

         Set<class_2960> localTag = ClientTags.getOrCreateLocalTag(tagKey);
         if (localTag != null && !localTag.isEmpty()) {
            BlockList.MinecraftOrCustomTagSet tagSet = new BlockList.MinecraftOrCustomTagSet(resource, null, localTag);
            return new BlockConditionWidget.BlockConditionState(null, null, tagSet);
         }

         if (!blockStr.contains(":")) {
            tagOpt = class_7923.field_41175
               .method_40272()
               .filter(pair -> ((class_6862)pair.getFirst()).comp_327().method_12832().equals(resource.method_12832()))
               .findAny()
               .map(Pair::getSecond);
            if (tagOpt.isPresent()) {
               class_6888<class_2248> tag = tagOpt.get();
               BlockList.MinecraftOrCustomTagSet tagSet = new BlockList.MinecraftOrCustomTagSet(resource, tag, null, null);
               return new BlockConditionWidget.BlockConditionState(null, null, tagSet);
            }

            String[] searchLocations = new String[]{"axiom", "color", "material"};

            for (String namespace : searchLocations) {
               try {
                  class_2960 newResource = class_2960.method_60654(namespace + ":" + blockStr);
                  tagKey = class_6862.method_40092(class_7924.field_41254, newResource);
                  localTag = ClientTags.getOrCreateLocalTag(tagKey);
                  if (localTag != null && !localTag.isEmpty()) {
                     BlockList.MinecraftOrCustomTagSet tagSet = new BlockList.MinecraftOrCustomTagSet(newResource, null, localTag);
                     return new BlockConditionWidget.BlockConditionState(null, null, tagSet);
                  }
               } catch (class_151 var13) {
               }
            }
         }

         throw new CmdStringConverter.CmdStringParseException(start, start + blockStr.length() + 1, "unknown block tag");
      } else {
         Set<String> nonDefaultProperties = new HashSet<>();
         CustomBlockState customBlockState = ServerCustomBlocks.deserialize(blockStr, nonDefaultProperties);
         if (customBlockState == null) {
            throw new CmdStringConverter.CmdStringParseException(start, start + blockStr.length() + 1, "unknown block");
         }

         Map<class_2769<?>, Comparable<?>> selectedProperties = new HashMap<>();

         for (class_2769<?> property : customBlockState.getProperties()) {
            if (nonDefaultProperties.contains(property.method_11899())) {
               selectedProperties.put(property, customBlockState.getProperty((class_2769<Comparable<?>>)property));
            } else {
               selectedProperties.put(property, null);
            }
         }

         return new BlockConditionWidget.BlockConditionState(customBlockState.getCustomBlock(), selectedProperties, null);
      }
   }

   public static String toCmdString(MaskElement maskElement) {
      StringBuilder stringBuilder = new StringBuilder();
      addToCmdString(stringBuilder, maskElement, new BooleanWrapper(false));
      String string = stringBuilder.toString();
      if (string.startsWith("(") && string.endsWith(")")) {
         string = string.substring(1, string.length() - 1);
      }

      return string;
   }

   private static void addToCmdString(StringBuilder stringBuilder, MaskElement maskElement, BooleanWrapper negate) {
      if (maskElement instanceof BothMaskElement bothMaskElement) {
         if (negate.value) {
            stringBuilder.append("!");
            negate.value = false;
         }

         stringBuilder.append("(");
         addToCmdString(stringBuilder, bothMaskElement.getChild1(), new BooleanWrapper(false));
         stringBuilder.append(" & ");
         addToCmdString(stringBuilder, bothMaskElement.getChild2(), new BooleanWrapper(false));
         stringBuilder.append(")");
      } else if (maskElement instanceof AllMaskElement allMaskElement) {
         if (negate.value) {
            stringBuilder.append("!");
            negate.value = false;
         }

         stringBuilder.append("(");
         MaskElement[] children = allMaskElement.getChildren();

         for (int i = 0; i < children.length; i++) {
            if (i > 0) {
               stringBuilder.append(" & ");
            }

            addToCmdString(stringBuilder, children[i], new BooleanWrapper(false));
         }

         stringBuilder.append(")");
      } else if (maskElement instanceof EitherMaskElement eitherMaskElement) {
         MaskElement left = eitherMaskElement.getChild1();
         MaskElement right = eitherMaskElement.getChild2();
         if (negate.value) {
            stringBuilder.append("!");
            negate.value = false;
         }

         stringBuilder.append("(");
         addToCmdString(stringBuilder, left, new BooleanWrapper(false));
         stringBuilder.append(" | ");
         addToCmdString(stringBuilder, right, new BooleanWrapper(false));
         stringBuilder.append(")");
      } else if (maskElement instanceof AnyMaskElement anyMaskElement) {
         MaskElement[] children = anyMaskElement.getChildren();
         if (negate.value) {
            stringBuilder.append("!");
            negate.value = false;
         }

         stringBuilder.append("(");

         for (int i = 0; i < children.length; i++) {
            MaskElement child = children[i];
            if (child != null) {
               if (i > 0) {
                  stringBuilder.append(" | ");
               }

               addToCmdString(stringBuilder, children[i], new BooleanWrapper(false));
            }
         }

         stringBuilder.append(")");
      } else if (maskElement instanceof NotMaskElement notMaskElement) {
         BooleanWrapper booleanWrapper = new BooleanWrapper(true);
         StringBuilder childBuilder = new StringBuilder();
         addToCmdString(childBuilder, notMaskElement.getChild(), booleanWrapper);
         if (booleanWrapper.value) {
            stringBuilder.append("!(");
            stringBuilder.append(childBuilder);
            stringBuilder.append(")");
         } else {
            stringBuilder.append(childBuilder);
         }
      } else if (maskElement instanceof OffsetMaskElement offsetMaskElement) {
         stringBuilder.append("offset(");
         stringBuilder.append(offsetMaskElement.getOffsetX());
         stringBuilder.append(",");
         stringBuilder.append(offsetMaskElement.getOffsetY());
         stringBuilder.append(",");
         stringBuilder.append(offsetMaskElement.getOffsetZ());
         stringBuilder.append("){ ");
         addToCmdString(stringBuilder, offsetMaskElement.getChild(), new BooleanWrapper(false));
         stringBuilder.append(" }");
      } else if (maskElement instanceof BiomeConditionMaskElement biomeConditionMaskElement) {
         if (negate.value) {
            stringBuilder.append("biome != ");
            negate.value = false;
         } else {
            stringBuilder.append("biome = ");
         }

         stringBuilder.append(convertResource(biomeConditionMaskElement.getMatchBiome().method_29177()));
      } else if (maskElement instanceof GenericBlockConditionMaskElement blockConditionMaskElement) {
         stringBuilder.append(blockConditionMaskElement.cmdStringName());
         if (negate.value) {
            stringBuilder.append(" != ");
            negate.value = false;
         } else {
            stringBuilder.append(" = ");
         }

         appendBlockConditions(stringBuilder, blockConditionMaskElement.getConditionStates());
      } else if (maskElement instanceof CoordMaskElement coordMaskElement) {
         stringBuilder.append(coordMaskElement.getAxis().method_10174().toLowerCase(Locale.ROOT));
         stringBuilder.append(" ");

         stringBuilder.append(switch (coordMaskElement.getComparison()) {
            case 0 -> "=";
            case 1 -> "!=";
            case 2 -> "<";
            case 3 -> ">";
            case 4 -> "<=";
            case 5 -> ">=";
            default -> throw new FaultyImplementationError();
         });
         stringBuilder.append(" ").append(coordMaskElement.getValue());
      } else if (maskElement instanceof AngleMaskElement angleMaskElement) {
         stringBuilder.append("angle ");

         stringBuilder.append(switch (angleMaskElement.getComparison()) {
            case 0 -> "=";
            case 1 -> "!=";
            case 2 -> "<";
            case 3 -> ">";
            case 4 -> "<=";
            case 5 -> ">=";
            default -> throw new FaultyImplementationError();
         });
         stringBuilder.append(" ").append(angleMaskElement.getAngle());
      } else {
         if (!(maskElement instanceof GenericSingleMaskElement genericSingleMaskElement)) {
            throw new UnsupportedOperationException("Don't know how to convert " + maskElement.getClass());
         }

         if (negate.value) {
            stringBuilder.append("!");
            negate.value = false;
         }

         stringBuilder.append(genericSingleMaskElement.cmdStringName());
      }
   }

   private static void appendBlockConditions(StringBuilder stringBuilder, List<BlockConditionWidget.BlockConditionState> conditions) {
      if (conditions.size() == 1) {
         appendBlockCondition(stringBuilder, conditions.get(0));
      } else {
         boolean first = true;
         stringBuilder.append("[");

         for (BlockConditionWidget.BlockConditionState condition : conditions) {
            if (first) {
               first = false;
            } else {
               stringBuilder.append(",");
            }

            appendBlockCondition(stringBuilder, condition);
         }

         stringBuilder.append("]");
      }
   }

   private static void appendBlockCondition(StringBuilder stringBuilder, BlockConditionWidget.BlockConditionState condition) {
      if (condition.tag() != null) {
         stringBuilder.append("#");
         stringBuilder.append(convertResource(condition.tag().name()));
      } else {
         stringBuilder.append(convertResource(condition.block().axiom$getIdentifier()));
         Map<class_2769<?>, Comparable<?>> map = condition.selectedProperties();
         boolean empty = true;

         for (Entry<class_2769<?>, Comparable<?>> entry : map.entrySet()) {
            if (entry.getValue() != null) {
               if (empty) {
                  stringBuilder.append("[");
                  empty = false;
               } else {
                  stringBuilder.append(",");
               }

               stringBuilder.append(entry.getKey().method_11899());
               stringBuilder.append("=");
               stringBuilder.append(entry.getValue().toString().toLowerCase(Locale.ROOT));
            }
         }

         if (!empty) {
            stringBuilder.append("]");
         }
      }
   }

   private static String convertResource(class_2960 resourceLocation) {
      return resourceLocation.method_12836().equals("minecraft") ? resourceLocation.method_12832() : resourceLocation.toString();
   }

   public static final class CmdStringParseException extends RuntimeException {
      public final int start;
      public final int end;
      public final String message;

      public CmdStringParseException(int start, int end, String message) {
         this.start = start;
         this.end = end;
         this.message = message;
      }
   }
}
