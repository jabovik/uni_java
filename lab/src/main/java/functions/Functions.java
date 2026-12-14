package functions;

import functions.meta.*;

public final class Functions {

    private Functions() {}

    public static Function scale(Function f, double scaleX, double scaleY) {
        return new Scale(f, scaleX, scaleY);
    }

    public static Function shift(Function f, double shiftX, double shiftY) {
        return new Shift(f, shiftX, shiftY);
    }

    public static Function power(Function f, double power) {
        return new Power(f, power);
    }

    public static Function sum(Function f1, Function f2) {
        return new Sum(f1, f2);
    }

    public static Function mult(Function f1, Function f2) {
        return new Mult(f1, f2);
    }

    public static Function composition(Function f1, Function f2) {
        return new Composition(f1, f2);
    }
    // Метод вычисления интеграла методом трапеций
    public static double integrate(Function f, double leftBorder, double rightBorder, double step){
        if(leftBorder < f.getLeftDomainBorder() || rightBorder > f.getRightDomainBorder()){
            throw new IllegalArgumentException("Borders are out of function domain");
        }
        if(leftBorder > rightBorder){
            throw new IllegalArgumentException("Left border is greater than right border");
        }
        if(step <= 0){
            throw new IllegalArgumentException("Step must be positive");
        }
        if(step > (rightBorder - leftBorder)){
            throw new IllegalArgumentException("Step is too large for the given interval");
        }
        double sum = 0;
        for(double x = leftBorder; x < rightBorder; x += step){
            double maxStep = Math.min(step, rightBorder - x);
            sum += (f.getFunctionValue(x) + f.getFunctionValue(x + maxStep)) * maxStep / 2;
        }
        return sum;
    }
}