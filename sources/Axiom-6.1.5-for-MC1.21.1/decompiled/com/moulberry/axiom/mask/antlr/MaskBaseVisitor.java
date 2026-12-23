package com.moulberry.axiom.mask.antlr;

import org.antlr.axiom.v4.runtime.tree.AbstractParseTreeVisitor;

public class MaskBaseVisitor<T> extends AbstractParseTreeVisitor<T> implements MaskVisitor<T> {
   @Override
   public T visitMask(MaskParser.MaskContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementCmpBlock(MaskParser.MaskElementCmpBlockContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementOr(MaskParser.MaskElementOrContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementParen(MaskParser.MaskElementParenContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementSingle(MaskParser.MaskElementSingleContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementAnd(MaskParser.MaskElementAndContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementCmpNumeric(MaskParser.MaskElementCmpNumericContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementOffset(MaskParser.MaskElementOffsetContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementCmpBiome(MaskParser.MaskElementCmpBiomeContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMaskElementNot(MaskParser.MaskElementNotContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMultiBiomeMatch(MaskParser.MultiBiomeMatchContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitMultiBlockMatch(MaskParser.MultiBlockMatchContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitBlockMatch(MaskParser.BlockMatchContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitProperty(MaskParser.PropertyContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNear(MaskParser.NearContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitSingle(MaskParser.SingleContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitCmpBlock(MaskParser.CmpBlockContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitCmpBiome(MaskParser.CmpBiomeContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitCmpNumeric(MaskParser.CmpNumericContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNumericPow(MaskParser.NumericPowContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNumericMultOrDiv(MaskParser.NumericMultOrDivContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNumericParen(MaskParser.NumericParenContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNumericAddOrSubtract(MaskParser.NumericAddOrSubtractContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitNumericLiteral(MaskParser.NumericLiteralContext ctx) {
      return this.visitChildren(ctx);
   }

   @Override
   public T visitIdentifier(MaskParser.IdentifierContext ctx) {
      return this.visitChildren(ctx);
   }
}
