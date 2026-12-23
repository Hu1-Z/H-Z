package crash_assistant_relocated_libs.jexl3.parser;

public interface ParserTreeConstants {
   int JJTJEXLSCRIPT = 0;
   int JJTANNOTATION = 1;
   int JJTANNOTATEDSTATEMENT = 2;
   int JJTVOID = 3;
   int JJTBLOCK = 4;
   int JJTJEXLLAMBDA = 5;
   int JJTAMBIGUOUS = 6;
   int JJTIFSTATEMENT = 7;
   int JJTTRYSTATEMENT = 8;
   int JJTTRYRESOURCES = 9;
   int JJTWHILESTATEMENT = 10;
   int JJTDOWHILESTATEMENT = 11;
   int JJTRETURNSTATEMENT = 12;
   int JJTTHROWSTATEMENT = 13;
   int JJTCONTINUE = 14;
   int JJTBREAK = 15;
   int JJTFOREACHSTATEMENT = 16;
   int JJTREFERENCE = 17;
   int JJTDEFINEVARS = 18;
   int JJTASSIGNMENT = 19;
   int JJTVAR = 20;
   int JJTSWITCHSTATEMENT = 21;
   int JJTCASESTATEMENT = 22;
   int JJTSWITCHEXPRESSION = 23;
   int JJTCASEEXPRESSION = 24;
   int JJTSETADDNODE = 25;
   int JJTSETMULTNODE = 26;
   int JJTSETDIVNODE = 27;
   int JJTSETMODNODE = 28;
   int JJTSETANDNODE = 29;
   int JJTSETORNODE = 30;
   int JJTSETXORNODE = 31;
   int JJTSETSUBNODE = 32;
   int JJTSETSHIFTLEFTNODE = 33;
   int JJTSETSHIFTRIGHTNODE = 34;
   int JJTSETSHIFTRIGHTUNSIGNEDNODE = 35;
   int JJTTERNARYNODE = 36;
   int JJTNULLPNODE = 37;
   int JJTORNODE = 38;
   int JJTANDNODE = 39;
   int JJTBITWISEORNODE = 40;
   int JJTBITWISEXORNODE = 41;
   int JJTBITWISEANDNODE = 42;
   int JJTEQNODE = 43;
   int JJTNENODE = 44;
   int JJTEQSNODE = 45;
   int JJTNESNODE = 46;
   int JJTRANGENODE = 47;
   int JJTLTNODE = 48;
   int JJTGTNODE = 49;
   int JJTLENODE = 50;
   int JJTGENODE = 51;
   int JJTERNODE = 52;
   int JJTNRNODE = 53;
   int JJTSWNODE = 54;
   int JJTNSWNODE = 55;
   int JJTEWNODE = 56;
   int JJTNEWNODE = 57;
   int JJTINSTANCEOF = 58;
   int JJTNOTINSTANCEOF = 59;
   int JJTSHIFTLEFTNODE = 60;
   int JJTSHIFTRIGHTNODE = 61;
   int JJTSHIFTRIGHTUNSIGNEDNODE = 62;
   int JJTADDNODE = 63;
   int JJTSUBNODE = 64;
   int JJTMULNODE = 65;
   int JJTDIVNODE = 66;
   int JJTMODNODE = 67;
   int JJTUNARYMINUSNODE = 68;
   int JJTUNARYPLUSNODE = 69;
   int JJTBITWISECOMPLNODE = 70;
   int JJTNOTNODE = 71;
   int JJTEMPTYFUNCTION = 72;
   int JJTSIZEFUNCTION = 73;
   int JJTDECREMENTGETNODE = 74;
   int JJTINCREMENTGETNODE = 75;
   int JJTGETINCREMENTNODE = 76;
   int JJTGETDECREMENTNODE = 77;
   int JJTIDENTIFIER = 78;
   int JJTNAMESPACEIDENTIFIER = 79;
   int JJTNUMBERLITERAL = 80;
   int JJTNULLLITERAL = 81;
   int JJTTRUENODE = 82;
   int JJTFALSENODE = 83;
   int JJTSTRINGLITERAL = 84;
   int JJTJXLTLITERAL = 85;
   int JJTREGEXLITERAL = 86;
   int JJTEXTENDEDLITERAL = 87;
   int JJTARRAYLITERAL = 88;
   int JJTMAPLITERAL = 89;
   int JJTMAPENTRY = 90;
   int JJTSETLITERAL = 91;
   int JJTARGUMENTS = 92;
   int JJTFUNCTIONNODE = 93;
   int JJTQUALIFIEDIDENTIFIER = 94;
   int JJTCONSTRUCTORNODE = 95;
   int JJTIDENTIFIERACCESS = 96;
   int JJTIDENTIFIERACCESSJXLT = 97;
   int JJTIDENTIFIERACCESSSAFE = 98;
   int JJTIDENTIFIERACCESSSAFEJXLT = 99;
   int JJTARRAYACCESS = 100;
   int JJTMETHODNODE = 101;
   int JJTREFERENCEEXPRESSION = 102;
   String[] jjtNodeName = new String[]{
      "JexlScript",
      "Annotation",
      "AnnotatedStatement",
      "void",
      "Block",
      "JexlLambda",
      "Ambiguous",
      "IfStatement",
      "TryStatement",
      "TryResources",
      "WhileStatement",
      "DoWhileStatement",
      "ReturnStatement",
      "ThrowStatement",
      "Continue",
      "Break",
      "ForeachStatement",
      "Reference",
      "DefineVars",
      "Assignment",
      "Var",
      "SwitchStatement",
      "CaseStatement",
      "SwitchExpression",
      "CaseExpression",
      "SetAddNode",
      "SetMultNode",
      "SetDivNode",
      "SetModNode",
      "SetAndNode",
      "SetOrNode",
      "SetXorNode",
      "SetSubNode",
      "SetShiftLeftNode",
      "SetShiftRightNode",
      "SetShiftRightUnsignedNode",
      "TernaryNode",
      "NullpNode",
      "OrNode",
      "AndNode",
      "BitwiseOrNode",
      "BitwiseXorNode",
      "BitwiseAndNode",
      "EQNode",
      "NENode",
      "EQSNode",
      "NESNode",
      "RangeNode",
      "LTNode",
      "GTNode",
      "LENode",
      "GENode",
      "ERNode",
      "NRNode",
      "SWNode",
      "NSWNode",
      "EWNode",
      "NEWNode",
      "InstanceOf",
      "NotInstanceOf",
      "ShiftLeftNode",
      "ShiftRightNode",
      "ShiftRightUnsignedNode",
      "AddNode",
      "SubNode",
      "MulNode",
      "DivNode",
      "ModNode",
      "UnaryMinusNode",
      "UnaryPlusNode",
      "BitwiseComplNode",
      "NotNode",
      "EmptyFunction",
      "SizeFunction",
      "DecrementGetNode",
      "IncrementGetNode",
      "GetIncrementNode",
      "GetDecrementNode",
      "Identifier",
      "NamespaceIdentifier",
      "NumberLiteral",
      "NullLiteral",
      "TrueNode",
      "FalseNode",
      "StringLiteral",
      "JxltLiteral",
      "RegexLiteral",
      "ExtendedLiteral",
      "ArrayLiteral",
      "MapLiteral",
      "MapEntry",
      "SetLiteral",
      "Arguments",
      "FunctionNode",
      "QualifiedIdentifier",
      "ConstructorNode",
      "IdentifierAccess",
      "IdentifierAccessJxlt",
      "IdentifierAccessSafe",
      "IdentifierAccessSafeJxlt",
      "ArrayAccess",
      "MethodNode",
      "ReferenceExpression"
   };
}
