import org.dvare.config.RuleConfiguration;
import org.dvare.exceptions.parser.ExpressionParseException;
import org.dvare.expression.Expression;
import org.dvare.expression.ExpressionInfo;
import org.dvare.expression.datatype.DataType;
import org.dvare.expression.operation.OperationType;

import java.util.Set;

/** Inspect a compiled rule and check a diagnostic without executing user code. */
public class InspectRule {
    public record Order(String code, Integer units) {}

    /** Verify metadata for twice(units) and the suggestion for a misspelled column. */
    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration();
        String rule = "FUNCTION twice(n:IntegerType) n * 2 ENDFUNCTION twice(units)";
        Expression expression = rules.compile(rule, Order.class).getExpression();
        ExpressionInfo info = expression.inspect();
        System.out.println(info.variables());
        System.out.println(info.functions());
        System.out.println(info.operations());
        System.out.println(info.returnType());
        if (!info.variables().equals(Set.of("units")) || !info.functions().equals(Set.of("twice"))
                || !info.operations().equals(Set.of(OperationType.FUNCTION, OperationType.MUL))
                || info.returnType() != DataType.IntegerType) {
            throw new AssertionError(info);
        }

        String invalid = "TupleList(code,units) -> sort(unts DESC)";
        try {
            rules.compile(invalid, Order.class);
            throw new AssertionError("Expected an unknown field");
        } catch (ExpressionParseException error) {
            System.out.println(error.getMessage());
            if (error.getPosition() != invalid.indexOf("unts") || !error.getMessage().contains("Did you mean 'units'?")) {
                throw error;
            }
        }
    }
}
