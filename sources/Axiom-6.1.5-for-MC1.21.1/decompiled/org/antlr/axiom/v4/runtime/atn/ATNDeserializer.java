package org.antlr.axiom.v4.runtime.atn;

import java.io.InvalidClassException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.antlr.axiom.v4.runtime.misc.IntervalSet;
import org.antlr.axiom.v4.runtime.misc.Pair;

public class ATNDeserializer {
   public static final int SERIALIZED_VERSION = 3;
   private static final UUID BASE_SERIALIZED_UUID = UUID.fromString("33761B2D-78BB-4A43-8B0B-4F5BEE8AACF3");
   private static final UUID ADDED_PRECEDENCE_TRANSITIONS = UUID.fromString("1DA0C57D-6C06-438A-9B27-10BCB3CE0F61");
   private static final UUID ADDED_LEXER_ACTIONS = UUID.fromString("AADB8D7E-AEEF-4415-AD2B-8204D6CF042E");
   private static final UUID ADDED_UNICODE_SMP = UUID.fromString("59627784-3BE5-417A-B9EB-8131A7286089");
   private static final List<UUID> SUPPORTED_UUIDS = new ArrayList<>();
   public static final UUID SERIALIZED_UUID = ADDED_UNICODE_SMP;
   private final ATNDeserializationOptions deserializationOptions;

   static ATNDeserializer.UnicodeDeserializer getUnicodeDeserializer(ATNDeserializer.UnicodeDeserializingMode mode) {
      return mode == ATNDeserializer.UnicodeDeserializingMode.UNICODE_BMP ? new ATNDeserializer.UnicodeDeserializer() {
         @Override
         public int readUnicode(char[] data, int p) {
            return ATNDeserializer.toInt(data[p]);
         }

         @Override
         public int size() {
            return 1;
         }
      } : new ATNDeserializer.UnicodeDeserializer() {
         @Override
         public int readUnicode(char[] data, int p) {
            return ATNDeserializer.toInt32(data, p);
         }

         @Override
         public int size() {
            return 2;
         }
      };
   }

   public ATNDeserializer() {
      this(ATNDeserializationOptions.getDefaultOptions());
   }

   public ATNDeserializer(ATNDeserializationOptions deserializationOptions) {
      if (deserializationOptions == null) {
         deserializationOptions = ATNDeserializationOptions.getDefaultOptions();
      }

      this.deserializationOptions = deserializationOptions;
   }

   protected static boolean isFeatureSupported(UUID feature, UUID actualUuid) {
      int featureIndex = SUPPORTED_UUIDS.indexOf(feature);
      return featureIndex < 0 ? false : SUPPORTED_UUIDS.indexOf(actualUuid) >= featureIndex;
   }

   public ATN deserialize(char[] data) {
      data = (char[])data.clone();

      for (int i = 1; i < data.length; i++) {
         data[i] = (char)(data[i] - 2);
      }

      int p = 0;
      int version = toInt(data[p++]);
      if (version != SERIALIZED_VERSION) {
         String reason = String.format(Locale.getDefault(), "Could not deserialize ATN with version %d (expected %d).", version, SERIALIZED_VERSION);
         throw new UnsupportedOperationException(new InvalidClassException(ATN.class.getName(), reason));
      }

      UUID uuid = toUUID(data, p);
      p += 8;
      if (!SUPPORTED_UUIDS.contains(uuid)) {
         String reason = String.format(Locale.getDefault(), "Could not deserialize ATN with UUID %s (expected %s or a legacy UUID).", uuid, SERIALIZED_UUID);
         throw new UnsupportedOperationException(new InvalidClassException(ATN.class.getName(), reason));
      }

      boolean supportsPrecedencePredicates = isFeatureSupported(ADDED_PRECEDENCE_TRANSITIONS, uuid);
      boolean supportsLexerActions = isFeatureSupported(ADDED_LEXER_ACTIONS, uuid);
      ATNType grammarType = ATNType.values()[toInt(data[p++])];
      int maxTokenType = toInt(data[p++]);
      ATN atn = new ATN(grammarType, maxTokenType);
      List<Pair<LoopEndState, Integer>> loopBackStateNumbers = new ArrayList<>();
      List<Pair<BlockStartState, Integer>> endStateNumbers = new ArrayList<>();
      int nstates = toInt(data[p++]);

      for (int i = 0; i < nstates; i++) {
         int stype = toInt(data[p++]);
         if (stype == 0) {
            atn.addState(null);
         } else {
            int ruleIndex = toInt(data[p++]);
            if (ruleIndex == 65535) {
               ruleIndex = -1;
            }

            ATNState s = this.stateFactory(stype, ruleIndex);
            if (stype == 12) {
               int loopBackStateNumber = toInt(data[p++]);
               loopBackStateNumbers.add(new Pair<>((LoopEndState)s, loopBackStateNumber));
            } else if (s instanceof BlockStartState) {
               int endStateNumber = toInt(data[p++]);
               endStateNumbers.add(new Pair<>((BlockStartState)s, endStateNumber));
            }

            atn.addState(s);
         }
      }

      for (Pair<LoopEndState, Integer> pair : loopBackStateNumbers) {
         pair.a.loopBackState = atn.states.get(pair.b);
      }

      for (Pair<BlockStartState, Integer> pair : endStateNumbers) {
         pair.a.endState = (BlockEndState)atn.states.get(pair.b);
      }

      int numNonGreedyStates = toInt(data[p++]);

      for (int i = 0; i < numNonGreedyStates; i++) {
         int stateNumber = toInt(data[p++]);
         ((DecisionState)atn.states.get(stateNumber)).nonGreedy = true;
      }

      if (supportsPrecedencePredicates) {
         int numPrecedenceStates = toInt(data[p++]);

         for (int i = 0; i < numPrecedenceStates; i++) {
            int stateNumber = toInt(data[p++]);
            ((RuleStartState)atn.states.get(stateNumber)).isLeftRecursiveRule = true;
         }
      }

      int nrules = toInt(data[p++]);
      if (atn.grammarType == ATNType.LEXER) {
         atn.ruleToTokenType = new int[nrules];
      }

      atn.ruleToStartState = new RuleStartState[nrules];

      for (int i = 0; i < nrules; i++) {
         int s = toInt(data[p++]);
         RuleStartState startState = (RuleStartState)atn.states.get(s);
         atn.ruleToStartState[i] = startState;
         if (atn.grammarType == ATNType.LEXER) {
            int tokenType = toInt(data[p++]);
            if (tokenType == 65535) {
               tokenType = -1;
            }

            atn.ruleToTokenType[i] = tokenType;
            if (!isFeatureSupported(ADDED_LEXER_ACTIONS, uuid)) {
               int ix = toInt(data[p++]);
            }
         }
      }

      atn.ruleToStopState = new RuleStopState[nrules];

      for (ATNState state : atn.states) {
         if (state instanceof RuleStopState) {
            RuleStopState stopState = (RuleStopState)state;
            atn.ruleToStopState[state.ruleIndex] = stopState;
            atn.ruleToStartState[state.ruleIndex].stopState = stopState;
         }
      }

      int nmodes = toInt(data[p++]);

      for (int i = 0; i < nmodes; i++) {
         int s = toInt(data[p++]);
         atn.modeToStartState.add((TokensStartState)atn.states.get(s));
      }

      List<IntervalSet> sets = new ArrayList<>();
      p = this.deserializeSets(data, p, sets, getUnicodeDeserializer(ATNDeserializer.UnicodeDeserializingMode.UNICODE_BMP));
      if (isFeatureSupported(ADDED_UNICODE_SMP, uuid)) {
         p = this.deserializeSets(data, p, sets, getUnicodeDeserializer(ATNDeserializer.UnicodeDeserializingMode.UNICODE_SMP));
      }

      int nedges = toInt(data[p++]);

      for (int i = 0; i < nedges; i++) {
         int src = toInt(data[p]);
         int trg = toInt(data[p + 1]);
         int ttype = toInt(data[p + 2]);
         int arg1 = toInt(data[p + 3]);
         int arg2 = toInt(data[p + 4]);
         int arg3 = toInt(data[p + 5]);
         Transition trans = this.edgeFactory(atn, ttype, src, trg, arg1, arg2, arg3, sets);
         ATNState srcState = atn.states.get(src);
         srcState.addTransition(trans);
         p += 6;
      }

      for (ATNState state : atn.states) {
         for (int i = 0; i < state.getNumberOfTransitions(); i++) {
            Transition t = state.transition(i);
            if (t instanceof RuleTransition) {
               RuleTransition ruleTransition = (RuleTransition)t;
               int outermostPrecedenceReturn = -1;
               if (atn.ruleToStartState[ruleTransition.target.ruleIndex].isLeftRecursiveRule && ruleTransition.precedence == 0) {
                  outermostPrecedenceReturn = ruleTransition.target.ruleIndex;
               }

               EpsilonTransition returnTransition = new EpsilonTransition(ruleTransition.followState, outermostPrecedenceReturn);
               atn.ruleToStopState[ruleTransition.target.ruleIndex].addTransition(returnTransition);
            }
         }
      }

      for (ATNState state : atn.states) {
         if (state instanceof BlockStartState) {
            if (((BlockStartState)state).endState == null) {
               throw new IllegalStateException();
            }

            if (((BlockStartState)state).endState.startState != null) {
               throw new IllegalStateException();
            }

            ((BlockStartState)state).endState.startState = (BlockStartState)state;
         }

         if (state instanceof PlusLoopbackState) {
            PlusLoopbackState loopbackState = (PlusLoopbackState)state;

            for (int i = 0; i < loopbackState.getNumberOfTransitions(); i++) {
               ATNState target = loopbackState.transition(i).target;
               if (target instanceof PlusBlockStartState) {
                  ((PlusBlockStartState)target).loopBackState = loopbackState;
               }
            }
         } else if (state instanceof StarLoopbackState) {
            StarLoopbackState loopbackState = (StarLoopbackState)state;

            for (int i = 0; i < loopbackState.getNumberOfTransitions(); i++) {
               ATNState target = loopbackState.transition(i).target;
               if (target instanceof StarLoopEntryState) {
                  ((StarLoopEntryState)target).loopBackState = loopbackState;
               }
            }
         }
      }

      int ndecisions = toInt(data[p++]);

      for (int i = 1; i <= ndecisions; i++) {
         int s = toInt(data[p++]);
         DecisionState decState = (DecisionState)atn.states.get(s);
         atn.decisionToState.add(decState);
         decState.decision = i - 1;
      }

      if (atn.grammarType == ATNType.LEXER) {
         if (supportsLexerActions) {
            atn.lexerActions = new LexerAction[toInt(data[p++])];

            for (int i = 0; i < atn.lexerActions.length; i++) {
               LexerActionType actionType = LexerActionType.values()[toInt(data[p++])];
               int data1 = toInt(data[p++]);
               if (data1 == 65535) {
                  data1 = -1;
               }

               int data2 = toInt(data[p++]);
               if (data2 == 65535) {
                  data2 = -1;
               }

               LexerAction lexerAction = this.lexerActionFactory(actionType, data1, data2);
               atn.lexerActions[i] = lexerAction;
            }
         } else {
            List<LexerAction> legacyLexerActions = new ArrayList<>();

            for (ATNState state : atn.states) {
               for (int i = 0; i < state.getNumberOfTransitions(); i++) {
                  Transition transition = state.transition(i);
                  if (transition instanceof ActionTransition) {
                     int ruleIndex = ((ActionTransition)transition).ruleIndex;
                     int actionIndex = ((ActionTransition)transition).actionIndex;
                     LexerCustomAction lexerAction = new LexerCustomAction(ruleIndex, actionIndex);
                     state.setTransition(i, new ActionTransition(transition.target, ruleIndex, legacyLexerActions.size(), false));
                     legacyLexerActions.add(lexerAction);
                  }
               }
            }

            atn.lexerActions = legacyLexerActions.toArray(new LexerAction[legacyLexerActions.size()]);
         }
      }

      this.markPrecedenceDecisions(atn);
      if (this.deserializationOptions.isVerifyATN()) {
         this.verifyATN(atn);
      }

      if (this.deserializationOptions.isGenerateRuleBypassTransitions() && atn.grammarType == ATNType.PARSER) {
         atn.ruleToTokenType = new int[atn.ruleToStartState.length];

         for (int i = 0; i < atn.ruleToStartState.length; i++) {
            atn.ruleToTokenType[i] = atn.maxTokenType + i + 1;
         }

         for (int i = 0; i < atn.ruleToStartState.length; i++) {
            BasicBlockStartState bypassStart = new BasicBlockStartState();
            bypassStart.ruleIndex = i;
            atn.addState(bypassStart);
            BlockEndState bypassStop = new BlockEndState();
            bypassStop.ruleIndex = i;
            atn.addState(bypassStop);
            bypassStart.endState = bypassStop;
            atn.defineDecisionState(bypassStart);
            bypassStop.startState = bypassStart;
            Transition excludeTransition = null;
            ATNState endState;
            if (!atn.ruleToStartState[i].isLeftRecursiveRule) {
               endState = atn.ruleToStopState[i];
            } else {
               endState = null;

               for (ATNState state : atn.states) {
                  if (state.ruleIndex == i && state instanceof StarLoopEntryState) {
                     ATNState maybeLoopEndState = state.transition(state.getNumberOfTransitions() - 1).target;
                     if (maybeLoopEndState instanceof LoopEndState
                        && maybeLoopEndState.epsilonOnlyTransitions
                        && maybeLoopEndState.transition(0).target instanceof RuleStopState) {
                        endState = state;
                        break;
                     }
                  }
               }

               if (endState == null) {
                  throw new UnsupportedOperationException("Couldn't identify final state of the precedence rule prefix section.");
               }

               excludeTransition = ((StarLoopEntryState)endState).loopBackState.transition(0);
            }

            for (ATNState state : atn.states) {
               for (Transition transition : state.transitions) {
                  if (transition != excludeTransition && transition.target == endState) {
                     transition.target = bypassStop;
                  }
               }
            }

            while (atn.ruleToStartState[i].getNumberOfTransitions() > 0) {
               Transition transition = atn.ruleToStartState[i].removeTransition(atn.ruleToStartState[i].getNumberOfTransitions() - 1);
               bypassStart.addTransition(transition);
            }

            atn.ruleToStartState[i].addTransition(new EpsilonTransition(bypassStart));
            bypassStop.addTransition(new EpsilonTransition(endState));
            ATNState matchState = new BasicState();
            atn.addState(matchState);
            matchState.addTransition(new AtomTransition(bypassStop, atn.ruleToTokenType[i]));
            bypassStart.addTransition(new EpsilonTransition(matchState));
         }

         if (this.deserializationOptions.isVerifyATN()) {
            this.verifyATN(atn);
         }
      }

      return atn;
   }

   private int deserializeSets(char[] data, int p, List<IntervalSet> sets, ATNDeserializer.UnicodeDeserializer unicodeDeserializer) {
      int nsets = toInt(data[p++]);

      for (int i = 0; i < nsets; i++) {
         int nintervals = toInt(data[p]);
         p++;
         IntervalSet set = new IntervalSet();
         sets.add(set);
         boolean containsEof = toInt(data[p++]) != 0;
         if (containsEof) {
            set.add(-1);
         }

         for (int j = 0; j < nintervals; j++) {
            int a = unicodeDeserializer.readUnicode(data, p);
            p += unicodeDeserializer.size();
            int b = unicodeDeserializer.readUnicode(data, p);
            p += unicodeDeserializer.size();
            set.add(a, b);
         }
      }

      return p;
   }

   protected void markPrecedenceDecisions(ATN atn) {
      for (ATNState state : atn.states) {
         if (state instanceof StarLoopEntryState && atn.ruleToStartState[state.ruleIndex].isLeftRecursiveRule) {
            ATNState maybeLoopEndState = state.transition(state.getNumberOfTransitions() - 1).target;
            if (maybeLoopEndState instanceof LoopEndState
               && maybeLoopEndState.epsilonOnlyTransitions
               && maybeLoopEndState.transition(0).target instanceof RuleStopState) {
               ((StarLoopEntryState)state).isPrecedenceDecision = true;
            }
         }
      }
   }

   protected void verifyATN(ATN atn) {
      for (ATNState state : atn.states) {
         if (state != null) {
            this.checkCondition(state.onlyHasEpsilonTransitions() || state.getNumberOfTransitions() <= 1);
            if (state instanceof PlusBlockStartState) {
               this.checkCondition(((PlusBlockStartState)state).loopBackState != null);
            }

            if (state instanceof StarLoopEntryState) {
               StarLoopEntryState starLoopEntryState = (StarLoopEntryState)state;
               this.checkCondition(starLoopEntryState.loopBackState != null);
               this.checkCondition(starLoopEntryState.getNumberOfTransitions() == 2);
               if (starLoopEntryState.transition(0).target instanceof StarBlockStartState) {
                  this.checkCondition(starLoopEntryState.transition(1).target instanceof LoopEndState);
                  this.checkCondition(!starLoopEntryState.nonGreedy);
               } else {
                  if (!(starLoopEntryState.transition(0).target instanceof LoopEndState)) {
                     throw new IllegalStateException();
                  }

                  this.checkCondition(starLoopEntryState.transition(1).target instanceof StarBlockStartState);
                  this.checkCondition(starLoopEntryState.nonGreedy);
               }
            }

            if (state instanceof StarLoopbackState) {
               this.checkCondition(state.getNumberOfTransitions() == 1);
               this.checkCondition(state.transition(0).target instanceof StarLoopEntryState);
            }

            if (state instanceof LoopEndState) {
               this.checkCondition(((LoopEndState)state).loopBackState != null);
            }

            if (state instanceof RuleStartState) {
               this.checkCondition(((RuleStartState)state).stopState != null);
            }

            if (state instanceof BlockStartState) {
               this.checkCondition(((BlockStartState)state).endState != null);
            }

            if (state instanceof BlockEndState) {
               this.checkCondition(((BlockEndState)state).startState != null);
            }

            if (state instanceof DecisionState) {
               DecisionState decisionState = (DecisionState)state;
               this.checkCondition(decisionState.getNumberOfTransitions() <= 1 || decisionState.decision >= 0);
            } else {
               this.checkCondition(state.getNumberOfTransitions() <= 1 || state instanceof RuleStopState);
            }
         }
      }
   }

   protected void checkCondition(boolean condition) {
      this.checkCondition(condition, null);
   }

   protected void checkCondition(boolean condition, String message) {
      if (!condition) {
         throw new IllegalStateException(message);
      }
   }

   protected static int toInt(char c) {
      return c;
   }

   protected static int toInt32(char[] data, int offset) {
      return data[offset] | data[offset + 1] << 16;
   }

   protected static long toLong(char[] data, int offset) {
      long lowOrder = toInt32(data, offset) & 4294967295L;
      return lowOrder | (long)toInt32(data, offset + 2) << 32;
   }

   protected static UUID toUUID(char[] data, int offset) {
      long leastSigBits = toLong(data, offset);
      long mostSigBits = toLong(data, offset + 4);
      return new UUID(mostSigBits, leastSigBits);
   }

   protected Transition edgeFactory(ATN atn, int type, int src, int trg, int arg1, int arg2, int arg3, List<IntervalSet> sets) {
      ATNState target = atn.states.get(trg);
      switch (type) {
         case 1:
            return new EpsilonTransition(target);
         case 2:
            if (arg3 != 0) {
               return new RangeTransition(target, -1, arg2);
            }

            return new RangeTransition(target, arg1, arg2);
         case 3:
            return new RuleTransition((RuleStartState)atn.states.get(arg1), arg2, arg3, target);
         case 4:
            return new PredicateTransition(target, arg1, arg2, arg3 != 0);
         case 5:
            if (arg3 != 0) {
               return new AtomTransition(target, -1);
            }

            return new AtomTransition(target, arg1);
         case 6:
            return new ActionTransition(target, arg1, arg2, arg3 != 0);
         case 7:
            return new SetTransition(target, sets.get(arg1));
         case 8:
            return new NotSetTransition(target, sets.get(arg1));
         case 9:
            return new WildcardTransition(target);
         case 10:
            return new PrecedencePredicateTransition(target, arg1);
         default:
            throw new IllegalArgumentException("The specified transition type is not valid.");
      }
   }

   protected ATNState stateFactory(int type, int ruleIndex) {
      ATNState s;
      switch (type) {
         case 0:
            return null;
         case 1:
            s = new BasicState();
            break;
         case 2:
            s = new RuleStartState();
            break;
         case 3:
            s = new BasicBlockStartState();
            break;
         case 4:
            s = new PlusBlockStartState();
            break;
         case 5:
            s = new StarBlockStartState();
            break;
         case 6:
            s = new TokensStartState();
            break;
         case 7:
            s = new RuleStopState();
            break;
         case 8:
            s = new BlockEndState();
            break;
         case 9:
            s = new StarLoopbackState();
            break;
         case 10:
            s = new StarLoopEntryState();
            break;
         case 11:
            s = new PlusLoopbackState();
            break;
         case 12:
            s = new LoopEndState();
            break;
         default:
            String message = String.format(Locale.getDefault(), "The specified state type %d is not valid.", type);
            throw new IllegalArgumentException(message);
      }

      s.ruleIndex = ruleIndex;
      return s;
   }

   protected LexerAction lexerActionFactory(LexerActionType type, int data1, int data2) {
      switch (type) {
         case CHANNEL:
            return new LexerChannelAction(data1);
         case CUSTOM:
            return new LexerCustomAction(data1, data2);
         case MODE:
            return new LexerModeAction(data1);
         case MORE:
            return LexerMoreAction.INSTANCE;
         case POP_MODE:
            return LexerPopModeAction.INSTANCE;
         case PUSH_MODE:
            return new LexerPushModeAction(data1);
         case SKIP:
            return LexerSkipAction.INSTANCE;
         case TYPE:
            return new LexerTypeAction(data1);
         default:
            String message = String.format(Locale.getDefault(), "The specified lexer action type %d is not valid.", type);
            throw new IllegalArgumentException(message);
      }
   }

   static {
      SUPPORTED_UUIDS.add(BASE_SERIALIZED_UUID);
      SUPPORTED_UUIDS.add(ADDED_PRECEDENCE_TRANSITIONS);
      SUPPORTED_UUIDS.add(ADDED_LEXER_ACTIONS);
      SUPPORTED_UUIDS.add(ADDED_UNICODE_SMP);
   }

   interface UnicodeDeserializer {
      int readUnicode(char[] var1, int var2);

      int size();
   }

   enum UnicodeDeserializingMode {
      UNICODE_BMP,
      UNICODE_SMP;
   }
}
