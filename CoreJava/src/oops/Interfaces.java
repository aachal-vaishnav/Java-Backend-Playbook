package oops;

interface Area{
    double pi = 3.14;
    double circleAre(double r);
    double rectangleAre(double l, double b);
}
interface Perimeter{ double pi = 3.14;
double circlePer(double r);
double rectanglePer(double l, double b);
}
class AreaPerimeter implements Area, Perimeter{
    public double circleAre(double r) {
        return Area.pi * r * r;
    }
    public double rectangleAre(double l, double b) {
        return l*b;
    }
    public double circlePer(double r) {
        return 2 * Area.pi * r;
    }
    public double rectanglePer(double l, double b) {
        return 2 * (l+b);
    }
}
abstract class Cir implements Area{
    public double circleAre(double r) {
        return pi * r * r;
    }
}

class Rect extends Cir{
    public double rectangleAre(double l, double b) {
        return l*b;
    }
}
public class Interfaces {
    public static void main(String[] args) {
        Rect r = new Rect();
        double circleArea = r.circleAre(2);
        double rectArea = r.rectangleAre(4,2);
        System.out.println("Circle Area:" + circleArea);
        System.out.println("Rectangle Area:"+ rectArea);

        AreaPerimeter ap = new AreaPerimeter();
        double ca = ap.circleAre(2);
        double ra = ap.rectangleAre(2,4);
        double cp = ap.circlePer(2);
        double rp = ap.rectanglePer(2,4);

        System.out.println("Circle Area:"+ca);
        System.out.println("Rectangle Area:"+ra);
        System.out.println("Circle Perimeter:"+cp);
        System.out.println("Rectangle Perimeter:"+rp);
    }
}
