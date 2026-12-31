import org.dvare.config.RuleConfiguration;

/** Run one trusted language preview rule with the inputs shown in the reference. */
public class LanguageExamples {
    public record Address(String city) {}
    public record Customer(Address address) {}
    public record Order(String code, Integer units, Customer customer) {}

    public static Object run(String rule) throws Exception {
        Order order = new Order("A12", 3, new Customer(null));
        return new RuleConfiguration().evaluate(rule, order);
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one rule");
        }
        System.out.println(run(args[0]));
    }
}
