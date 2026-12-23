package dev.hz.undead;

public final class HearthMathTest {
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    public static void main(String[] args){
        check(HearthMath.covers(32,16,-32),"inclusive protection boundaries");
        check(!HearthMath.covers(33,0,0)&&!HearthMath.covers(0,17,0),"outside protection");
        check(HearthMath.overlaps(64,32,-64)&&!HearthMath.overlaps(65,0,0),"overlap boundaries");
        check(HearthMath.normalize(180000)==180600,"warm");
        check(HearthMath.normalize(252000)==251400,"cool");
        check(HearthMath.normalize(215999)==216000&&HearthMath.normalize(216001)==216000,"no overshoot");
        check(HearthMath.normalize(216000)==216000,"normal stable");
        check(Math.abs(HearthMath.percent(2,574,25)-30.96)<0.00001,"infection sample");
        check(HearthMath.percent(2,0,25)==8.0&&HearthMath.percent(8,0,0)==0&&HearthMath.percent(30,0,25)==100,"diagnostic bounds");
        System.out.println("HearthMath tests passed");
    }
}
