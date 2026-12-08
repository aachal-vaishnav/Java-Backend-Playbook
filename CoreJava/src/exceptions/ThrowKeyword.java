package exceptions;

class MyException extends RuntimeException{
    public MyException(String s){
        super(s);
    }
}
public class ThrowKeyword {
    public static void main(String[] args) {
        int i = 20;
        int j = 0;
        try{
            j=18/i;
            if (j==0) throw new MyException("Dont want to print 0");
        } catch (MyException e) {
            System.out.println("Exception: "+ e);
        }
    }
}