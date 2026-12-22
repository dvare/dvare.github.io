import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.function.FunctionBinding;
import org.dvare.binding.model.ContextsBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;
import org.dvare.expression.Expression;
import org.dvare.expression.datatype.DataType;
import org.dvare.expression.datatype.IntegerType;
import org.dvare.parser.ExpressionParser;

/** Run a trusted rule against one order or a batch of orders. */
public class Order {
    public String code;
    public Integer units;
    public Float price;

    public Order() {}

    public Order(String code, Integer units, Float price) {
        this.code = code;
        this.units = units;
        this.price = price;
    }

    public Integer plus(Integer a, Integer b) {
        return a + b;
    }

    public static Object run(String rule, boolean batch) throws Exception {
        RuleConfiguration config = new RuleConfiguration();
        FunctionBinding plus = new FunctionBinding("plus", Order.class, IntegerType.class);
        plus.setParameters(Arrays.asList(DataType.IntegerType, DataType.IntegerType));
        config.registerFunction(plus);

        ContextsBinding types = new ContextsBinding();
        types.addContext("self", ExpressionParser.translate(Order.class));
        Expression expression = config.getParser().fromString(rule, types);

        List<Order> orders = new ArrayList<>(Arrays.asList(
                new Order("A12", 3, 2.5f),
                new Order("B34", 1, 4.0f),
                new Order("C56", 3, 1.5f)));
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", batch ? orders : orders.get(0));
        return config.getEvaluator().evaluate(new RuleBinding(expression), data);
    }

    public static void main(String[] args) throws Exception {
        String rule = args.length == 0 ? "units >= 2 and code -> startsWith('A')" : args[0];
        System.out.println(run(rule, args.length > 1 && "batch".equals(args[1])));
    }
}
