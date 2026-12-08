package oops;

class Computer{
    public void playMusic(){
        System.out.println("Music playing");
    }
    public String getMePen(int money){
        if(money>=10)return "Pen";
        return "Nothing";
    }
}
public class Methods {
    public static void main(String[] args) {
        Computer c = new Computer();
        c.playMusic();
        String s = c.getMePen(10);
        System.out.println(s);
    }
}