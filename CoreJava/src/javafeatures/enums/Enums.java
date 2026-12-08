package javafeatures.enums;

    enum Status {//now status is type so we can create a reference of it and use constants in it.
        Running,//0
        Failed,//1
        Pending,//2
        Success//3
    }

public class Enums {
    public static void main(String[] args) {
        Status pending = Status.Pending;
        Status failed = Status.Failed;
        Status running = Status.Running;
        Status success = Status.Success;

        System.out.println(running);
        System.out.println(failed);
        System.out.println(pending);
        System.out.println(success);

        System.out.println(success.ordinal());//output = 3

        Status[] value = Status.values();
        for (Status s : value){
            System.out.println(s);
        }

        Status s = Status.Success;
        if(s==Status.Running) System.out.println("All good");
        else if(s==Status.Pending) System.out.println("Please Wait");
        else if(s==Status.Failed) System.out.println("Try Again");
        else System.out.println("Done");

        switch (s){
            case Running -> System.out.println("All good");
            case Pending ->System.out.println("Please Wait");
            case Failed -> System.out.println("Try Again");
            default -> System.out.println("Done");
        }

        System.out.println(s.getClass().getSuperclass()); //class java.lang.Enum
    }
}
