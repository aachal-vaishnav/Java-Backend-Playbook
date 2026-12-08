package sealedclass;

sealed class A extends Thread permits B,C{

}
non-sealed  class B extends A{

}
final class C extends A{

}
class D extends B{

}
sealed interface X permits Y{

}

non-sealed interface Y extends X{

}
public class SealedClass {
    public static void main(String[] args) {

    }
}