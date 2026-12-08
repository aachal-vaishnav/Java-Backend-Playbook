package localvariabletypeinference;


public class Demo {
    //var a =10 //not allowed error
    public static void main(String[] args) {
        // int a = 9;
        var a = 9;
        var b = 10;
        int c; //not initialized it's okay no error at compile time
        //var d; //it is not okay because no value, no data type, error throw at runtime
        System.out.println(a+" "+b);
    }
}