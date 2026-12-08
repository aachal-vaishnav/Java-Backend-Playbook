package oops;

class An{
    public void showDataBelongToThis(){
        System.out.println("A show");
    }
}
class Bn extends An{
    @Override //annotations
    public void showDataBelongToThis(){
        System.out.println("B show");
    }
}
public class Annotations {
    public static void main(String[] args) {
        Bn obj = new Bn();
        obj.showDataBelongToThis();
    }
}