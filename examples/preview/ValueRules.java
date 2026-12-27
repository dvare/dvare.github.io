import java.math.BigDecimal;
import org.dvare.config.RuleConfiguration;

public class ValueRules {
    public String code;
    public BigDecimal price = new BigDecimal("0.10");
    public BigDecimal tax = new BigDecimal("0.20");

    public static void main(String[] args) throws Exception {
        RuleConfiguration config = new RuleConfiguration();
        ValueRules order = new ValueRules();
        String[] rules = {
            "code -> isNull()",
            "code -> coalesce('unknown')",
            "'  ' -> isBlank()",
            "'AbC' -> toUpperCase()",
            "'AbC' -> toLowerCase()",
            "'a.b' -> replace('.', '-')",
            "'a.b.' -> split('.')",
            "price + tax",
            "price < tax",
            "price = '0.100' -> toDecimal()",
            "'1.005' -> toDecimal() -> round(2)",
            "-5 -> abs()"
        };
        for (String rule : rules) {
            System.out.println(rule + " => " + config.evaluate(rule, order));
        }
    }
}
