package oops;

import java.util.Objects;

class Exam{
    String model;
    int price;
    public String toString(){
        return "hey";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Exam exam = (Exam) o;
        return price == exam.price && Objects.equals(model, exam.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(model, price);
    }
}
public class ObjectClass {
    public static void main(String[] args) {
        Exam e = new Exam();
        System.out.println(e);//without override -> oops.Exam@5f184fc6
        //with override
        System.out.println(e);//hey
        System.out.println(e.toString());//hey

    }
}