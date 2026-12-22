import org.dvare.binding.data.DataRow;
import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.model.ContextsBinding;
import org.dvare.binding.model.TypeBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;
import org.dvare.expression.Expression;
import org.dvare.expression.datatype.DataType;

/** Declare the variables first, then evaluate a rule with one row of values. */
public class FirstRule {
    public static void main(String[] args) throws Exception {
        TypeBinding types = new TypeBinding();
        types.addTypes("units", DataType.IntegerType);
        types.addTypes("code", DataType.StringType);

        ContextsBinding contexts = new ContextsBinding();
        contexts.addContext("self", types);
        RuleConfiguration config = new RuleConfiguration();
        String rule = "units >= 2 and code -> startsWith('A')";
        Expression expression = config.getParser().fromString(rule, contexts);

        DataRow row = new DataRow();
        row.addData("units", 3);
        row.addData("code", "A12");
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", row);

        Object result = config.getEvaluator().evaluate(new RuleBinding(expression), data);
        System.out.println(result); // true
    }
}
