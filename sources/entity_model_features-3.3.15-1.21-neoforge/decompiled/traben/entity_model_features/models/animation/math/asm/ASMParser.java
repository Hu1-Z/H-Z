package traben.entity_model_features.models.animation.math.asm;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodTooLargeException;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.MethodNode;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFException;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.AnimSetupContext;
import traben.entity_model_features.models.animation.EMFAnimationHandler;
import traben.entity_model_features.models.animation.math.expression_tree.MathComponent;
import traben.entity_model_features.models.animation.math.expression_tree.OldEMFAnimationHandler;
import traben.entity_model_features.utils.EMFUtils;

public class ASMParser {
   private static final AtomicLong id = new AtomicLong();
   private static final int CHUNK_INSNS = 2500;
   private static final Pattern P_BASTORE_FLOAT_TO_INT = Pattern.compile("bastore.*Reason:.*Type float .* is not assignable to integer", 32);
   private static final Pattern P_FASTORE_INT_TO_FLOAT = Pattern.compile("fastore.*Reason:.*Type integer .* is not assignable to float", 32);
   private static final Pattern P_FLOAT_TO_INT = Pattern.compile("Reason:.*Type float .* is not assignable to integer", 32);
   private static final Pattern P_INT_TO_FLOAT = Pattern.compile("Reason:.*Type integer .* is not assignable to float", 32);

   public static EMFAnimationHandler getOrNull(OldEMFAnimationHandler oldAnimationHandler, AnimSetupContext context) {
      try {
         ASMVariableHandler varHandler = new ASMVariableHandler();
         ASMParser.ASMExecutor executor = compileOrNull(oldAnimationHandler.oldAnimLines, varHandler);
         return executor == null ? null : new ASMAnimationHandler(executor, context, -1).complete(varHandler, context);
      } catch (ASMParser.NeedToSplitAnimationsException e) {
         List<ASMAnimationHandler> list = splitAndGetOrNull(context, oldAnimationHandler.oldAnimLines, oldAnimationHandler.modelName, 2);
         return list == null
            ? null
            : new MultiASMAnimationHandler(oldAnimationHandler.modelName, oldAnimationHandler.lines(), list.toArray(new ASMAnimationHandler[0]));
      }
   }

   @Nullable
   private static List<ASMAnimationHandler> splitAndGetOrNull(
      AnimSetupContext context, LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent> lines, String name, int splits
   ) {
      if (lines.size() < splits) {
         EMFUtils.logError(
            "ASMAnimationHandler failed to compile animation for "
               + name
               + " due to the lines being extremely long, Please consider breaking up your animation lines more"
         );
         return null;
      }

      int splitSize = (int)Math.ceil((double)lines.size() / splits);
      List<LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent>> splitList = new ArrayList<>(splits);
      Iterator<Entry<EMFAnimationHandler.AnimLineData, MathComponent>> iterator = lines.entrySet().iterator();

      while (iterator.hasNext()) {
         LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent> map = new LinkedHashMap<>();

         for (int i = 0; i < splitSize && iterator.hasNext(); i++) {
            Entry<EMFAnimationHandler.AnimLineData, MathComponent> entry = iterator.next();
            map.put(entry.getKey(), entry.getValue());
         }

         if (!map.isEmpty()) {
            splitList.add(map);
         }
      }

      try {
         ASMVariableHandler varHandler = new ASMVariableHandler();
         ArrayList<ASMAnimationHandler> list = new ArrayList<>(splitList.size());
         int index = 0;

         for (LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent> split : splitList) {
            if (!split.isEmpty()) {
               ASMParser.ASMExecutor executor = compileOrNull(split, varHandler);
               if (executor == null) {
                  return null;
               }

               list.add(new ASMAnimationHandler(executor, context, index++));
            }
         }

         for (ASMAnimationHandler handler : list) {
            handler.complete(varHandler, context);
         }

         return list.isEmpty() ? null : list;
      } catch (ASMParser.NeedToSplitAnimationsException e) {
         if (splits > 32) {
            EMFUtils.logError("ASMAnimationHandler failed to compile animation for " + name + " due to too being extremely large");
            return null;
         } else {
            return splitAndGetOrNull(context, lines, name, splits * 2);
         }
      }
   }

   static ASMParser.ASMExecutor compileOrNull(LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent> lines, ASMVariableHandler varNames) throws ASMParser.NeedToSplitAnimationsException {
      try {
         final String className = "traben.asm_generated.EMF_ASM_Parsed_" + id.incrementAndGet();
         ClassWriter cw = setupClass(className);
         MethodVisitor mv = cw.visitMethod(1, "execute", "([F[Z)V", null, null);
         mv.visitCode();
         String internalName = className.replace('.', '/');
         ArrayList<MethodNode> chunks = new ArrayList<>();
         MethodNode chunk = null;

         for (Entry<EMFAnimationHandler.AnimLineData, MathComponent> entry : lines.entrySet()) {
            EMFAnimationHandler.AnimLineData line = entry.getKey();
            MathComponent oldAnim = entry.getValue();
            assert oldAnim != null;
            if (chunk == null || chunk.instructions.size() > 2500) {
               chunk = new MethodNode(10, "eval" + chunks.size(), "([F[Z)V", null, null);
               chunks.add(chunk);
            }

            varNames.scope(line.isBoolean);
            line.asmIndex = varNames.asmPrepareStore(chunk, line.animKey);
            oldAnim.asmVisit(chunk, varNames);
            varNames.asmCompleteStore(chunk);
            varNames.scopePop();
            varNames.verifyEndOfParse();
         }

         for (MethodNode c : chunks) {
            mv.visitVarInsn(25, 1);
            mv.visitVarInsn(25, 2);
            mv.visitMethodInsn(184, internalName, c.name, c.desc, false);
            c.visitInsn(177);
            c.visitMaxs(0, 0);
            c.visitEnd();
            c.accept(cw);
         }

         mv.visitInsn(177);
         mv.visitMaxs(0, 0);
         mv.visitEnd();
         cw.visitEnd();
         final byte[] bytes = cw.toByteArray();
         var loader = new ClassLoader(ASMHelper.class.getClassLoader()) {
            public Class<?> define() {
               return this.defineClass(className, bytes, 0, bytes.length);
            }
         };
         Class<?> clazz = loader.define();
         ASMParser.ASMExecutor executor = (ASMParser.ASMExecutor)clazz.getConstructor().newInstance();
         return (f, b) -> {
            try {
               executor.execute(f, b);
            } catch (Throwable e) {
               EMFUtils.logError(" Math error: " + ex.getMessage());
               ex.printStackTrace();
               throw ex;
            }
         };
      } catch (Throwable e) {
         handleParseException(lines, e);
         return null;
      }
   }

   @NotNull
   private static ClassWriter setupClass(String className) {
      String internal = className.replace('.', '/');
      ClassWriter cw = new ClassWriter(3);
      cw.visit(61, 49, internal, null, "java/lang/Object", new String[]{Type.getInternalName(ASMParser.ASMExecutor.class)});
      MethodVisitor mv0 = cw.visitMethod(1, "<init>", "()V", null, null);
      mv0.visitCode();
      mv0.visitVarInsn(25, 0);
      mv0.visitMethodInsn(183, "java/lang/Object", "<init>", "()V", false);
      mv0.visitInsn(177);
      mv0.visitMaxs(1, 1);
      mv0.visitEnd();
      return cw;
   }

   private static void handleParseException(LinkedHashMap<EMFAnimationHandler.AnimLineData, MathComponent> lines, Throwable e) throws ASMParser.NeedToSplitAnimationsException {
      if (e instanceof MethodTooLargeException) {
         throw new ASMParser.NeedToSplitAnimationsException();
      }

      EMFUtils.logError("Failure parsing ASM:");
      StringWriter sw = new StringWriter();
      PrintWriter pw = new PrintWriter(sw);

      try {
         e.printStackTrace(pw);
      } catch (Throwable var9) {
         try {
            pw.close();
         } catch (Throwable var8) {
            var9.addSuppressed(var8);
         }

         throw var9;
      }

      pw.close();
      String var10 = sw.toString();
      boolean hadSimpleReason = true;
      if (P_BASTORE_FLOAT_TO_INT.matcher(var10).find()) {
         EMFUtils.logWarn(" - expected a boolean but found a number at the end of the expression?!");
      } else if (P_FASTORE_INT_TO_FLOAT.matcher(var10).find()) {
         EMFUtils.logWarn(" - expected a number but found a boolean at the end of the expression?!");
      } else if (P_FLOAT_TO_INT.matcher(var10).find()) {
         EMFUtils.logWarn(" - expected a boolean but found a number within the expression?!");
      } else if (P_INT_TO_FLOAT.matcher(var10).find()) {
         EMFUtils.logWarn(" - expected a number but found a boolean within the expression?!");
      } else {
         hadSimpleReason = false;
      }

      if (((EMFConfig)EMF.config().getConfig()).logModelCreationData) {
         StringBuilder sb = new StringBuilder("Animations:\n");

         for (EMFAnimationHandler.AnimLineData it : lines.keySet()) {
            sb.append("  - ").append(it.animKey).append(" : ").append(it.expression).append('\n');
         }

         EMFUtils.logWarn(sb.toString());
      }

      if (!hadSimpleReason || ((EMFConfig)EMF.config().getConfig()).logModelCreationData) {
         e.printStackTrace();
      }
   }

   public interface ASMExecutor {
      void execute(float[] var1, boolean[] var2) throws Throwable;
   }

   public static class NeedToSplitAnimationsException extends EMFException {
      public NeedToSplitAnimationsException() {
         super("ASMParser: ASM code is too large to be valid. We will split up the anims and try again.");
      }
   }
}
