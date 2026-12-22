import java.util.Arrays;
import org.dvare.binding.data.DataRow;
import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.function.FunctionBinding;
import org.dvare.binding.model.ContextsBinding;
import org.dvare.binding.model.TypeBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;
import org.dvare.expression.Expression;
import org.dvare.expression.datatype.DataType;
import org.dvare.expression.datatype.IntegerType;

/** Register a Java method before parsing a rule that calls it. */
public class OrderFunctions {
    public Integer plus(Integer a, Integer b) {
        return a + b;
    }

    public static Object run(String rule) throws Exception {
        RuleConfiguration config = new RuleConfiguration();
        FunctionBinding plus = new FunctionBinding("plus", OrderFunctions.class, IntegerType.class);
        plus.setParameters(Arrays.asList(DataType.IntegerType, DataType.IntegerType));
        config.registerFunction(plus);

        TypeBinding types = new TypeBinding();
        types.addTypes("units", DataType.IntegerType);
        ContextsBinding contexts = new ContextsBinding();
        contexts.addContext("self", types);
        Expression expression = config.getParser().fromString(rule, contexts);

        DataRow row = new DataRow();
        row.addData("units", 3);
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", row);
        return config.getEvaluator().evaluate(new RuleBinding(expression), data);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(run("fun (plus, units, 2)")); // 5
    }
}
