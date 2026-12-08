package oops;

class DesignCal{//class
    public int add(int num1, int num2){
        return  num1 + num2 ;
    }
}
public class Classes {
    public static void main(String[] args) {
        DesignCal desObj = new DesignCal();//object create
        int a = 4, b=5;
        int res = desObj.add(a,b);
        System.out.println(res);
    }
}