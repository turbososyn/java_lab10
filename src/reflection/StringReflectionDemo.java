package reflection;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class StringReflectionDemo {
    public void run(Scanner sc) throws Exception {
        String literal = "Hello World";
        System.out.println("Before (literal): " + literal);
        mutateStringValue(literal, "Modified");
        System.out.println("After  (literal): " + literal);

        System.out.println("\nEnter string from keyboard:");
        String input = sc.nextLine();
        System.out.println("Before (input): " + input);
        mutateStringValue(input, "Changed");
        System.out.println("After  (input): " + input);
    }

    private void mutateStringValue(String s, String newValue) throws Exception {
        Field f = String.class.getDeclaredField("value");
        f.setAccessible(true);

        Object v = f.get(s);
        if (v instanceof char[]) {
            f.set(s, newValue.toCharArray());
            return;
        }
        if (v instanceof byte[]) {
            f.set(s, newValue.getBytes(StandardCharsets.ISO_8859_1));
            return;
        }
        throw new IllegalStateException("Unsupported String value storage: " + v.getClass());
    }
}
