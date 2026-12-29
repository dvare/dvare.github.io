import java.math.BigDecimal;
import java.util.List;

import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;

/** Run aggregation rules against the batch used in the reference. */
public class AggregationExamples {
    public record Sale(String category, BigDecimal price, Integer units) {}

    public static Object run(String expression) throws Exception {
        RuleConfiguration configuration = new RuleConfiguration();
        RuleBinding rule = configuration.compile(expression, Sale.class);
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", List.of(
                new Sale("Books", new BigDecimal("10.00"), 1),
                new Sale("Games", null, 2),
                new Sale("Books", new BigDecimal("20.00"), 3)));
        return configuration.getEvaluator().evaluate(rule, data);
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one aggregation rule");
        }
        System.out.println(run(args[0]));
    }
}
