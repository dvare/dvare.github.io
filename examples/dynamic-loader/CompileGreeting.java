import java.util.Map;
import org.dvare.dynamic.compiler.DynamicCompiler;

public class CompileGreeting {
    public static void main(String[] args) throws Exception {
        String source = """
                package example;

                public class Greeting {
                    public static String hello(String name) {
                        return "Hello, ".concat(name).concat("!");
                    }
                }
                """;

        DynamicCompiler compiler = new DynamicCompiler();
        compiler.addSource("example.Greeting", source);
        Map<String, Class<?>> compiled = compiler.build();
        Class<?> greeting = compiled.get("example.Greeting");

        Object message = greeting.getMethod("hello", String.class).invoke(null, "Dvare");
        System.out.println(message);
    }
}
