package oops;

class Human1{
    private int age;
    private String name;

    Human1(){
        System.out.println("Constructor");
    }
    Human1(int age, String name){
        this.age = age;
        this.name = name;
    }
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

public class Constructors {
    public static void main(String[] args) {
        Human1 h1 = new Human1();//o/p-> constructor
        Human1 h2 = new Human1(22,"Aachal");
        System.out.println(h2.getAge());//22
        System.out.println(h2.getName());
    }
}
