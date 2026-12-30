import java.util.List;
import org.dvare.binding.function.FunctionBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.expression.datatype.DataType;
import org.dvare.expression.datatype.IntegerType;
import org.dvare.config.RuleConfiguration;

/** Register a function once and reuse two compiled rules for different orders. */
public class SharedFunctions {
    public record Order(Integer units) {}

    /** Calculate the subtotal at 20 per unit. */
    public Integer subtotal(Integer units) {
        return units * 20;
    }

    /** Print the fee and total for each order using the same function library. */
    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration();
        FunctionBinding subtotal = new FunctionBinding("subtotal", new SharedFunctions(), IntegerType.class);
        subtotal.setParameters(List.of(DataType.IntegerType));
        rules.registerFunction(subtotal);
        rules.registerFunction("""
                FUNCTION fee(n:IntegerType)
                  IF n >= 3 THEN 5 ELSE 10 ENDIF
                ENDFUNCTION
                """);
        RuleBinding fee = rules.compile("fee(units)", Order.class);
        RuleBinding total = rules.compile("subtotal(units) + fee(units)", Order.class);
        for (Order order : new Order[]{new Order(3), new Order(1)}) {
            System.out.println(rules.getEvaluator().evaluate(fee, order) + ", "
                    + rules.getEvaluator().evaluate(total, order));
        }
    }
}
