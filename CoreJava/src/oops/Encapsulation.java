package oops;

class Human{
    //we make data private so it can be accessible in same class only
    private int age;
    private String name;
    //so to access it we need get() method-> we gave all necessary condition who,why,how it can be accessible or not
    //to change we need set() method -> we gave all necessary condition who,why,how it can be change or not
    //it like permission for that data

    public int getAge(){
        return age;
    }
    public String getName(){
        return name;
    }

    public void setAge(int age){
        this.age = age;
    }
    public void setName(String name){
        this.name = name;
    }
}

public class Encapsulation{
    public static void main(String[] args) {
        Human h = new Human();
        //by this way anyone can get data no security no privacy
//        h.age = 22;
//        h.name = "Aachal";
//        System.out.println(h.name);
        h.setAge(22);
        h.setName("Aachal");
        System.out.println(h.getAge()+" "+h.getName());

    }
}