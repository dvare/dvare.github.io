package demo.functions;

import org.dvare.annotations.FunctionMethod;
import org.dvare.annotations.FunctionService;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;
import org.dvare.expression.datatype.DataType;

@FunctionService
public class ShippingFees {
    public record Order(Integer units) {}

    /** Charge 5 for orders below ten units. */
    @FunctionMethod(parameters = {DataType.IntegerType}, returnType = DataType.IntegerType)
    public Integer shippingFee(Integer units) {
        return units >= 10 ? 0 : 5;
    }

    /** Scan the package once and reuse the compiled rule for two orders. */
    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration("demo.functions");
        RuleBinding fee = rules.compile("function(shippingFee, units)", Order.class);
        System.out.println(rules.getEvaluator().evaluate(fee, new Order(2)));  // 5
        System.out.println(rules.getEvaluator().evaluate(fee, new Order(10))); // 0
    }
}
