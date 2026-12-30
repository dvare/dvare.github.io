import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;

/** Register a function once and reuse two compiled rules for different orders. */
public class SharedFunctions {
    public record Order(Integer units) {}

    /** Print the fee and total for each order using the same function library. */
    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration();
        rules.registerFunctions("""
                FUNCTION fee(n:IntegerType)
                  IF n >= 3 THEN 5 ELSE 10 ENDIF
                ENDFUNCTION
                """);
        RuleBinding fee = rules.compile("fee(units)", Order.class);
        RuleBinding total = rules.compile("units * 20 + fee(units)", Order.class);
        for (Order order : new Order[]{new Order(3), new Order(1)}) {
            System.out.println(rules.getEvaluator().evaluate(fee, order) + ", "
                    + rules.getEvaluator().evaluate(total, order));
        }
    }
}
