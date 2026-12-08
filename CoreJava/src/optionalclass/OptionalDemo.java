package optionalclass;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Laxmi", "John", "Kishor");
//        String name = names.stream()
//                .filter(str -> str.contains("x"))
//                .findFirst(); //returns type of Optional
//                //.findAny(); //returns type of Optional
        Optional<String> name = names.stream()
                .filter(str->str.contains("x"))
                .findFirst();
        System.out.println(name);
        //System.out.println(name.get()); //Exception in thread "main" java.util.NoSuchElementException: No value present
        System.out.println(name.orElse("Not Found"));//if name print name or else not found

        //second way
        String name1 = names.stream()
                .filter(str->str.contains("x"))
                .findFirst()
                .orElse("Not Found");
        System.out.println(name1);

    }
}