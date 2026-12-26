import java.util.List;
import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;

public class OrderWorkflows {
    public static final String ROUTE_ORDER = """
            IF code -> isBlank() or units <= 0 THEN 'Manual review'
            ELSE IF code -> trim() -> toUpperCase() -> startsWith('VIP-') and units >= 5
            THEN 'Priority'
            ELSE 'Standard'
            ENDIF
            """;

    public static final String SHIPPING_LABELS = """
            code -> map(let item:StringType -> trim() -> toUpperCase())
                 -> filter(let item:StringType -> startsWith('SHIP-'))
                 -> distinct() -> sort()
            """;

    public static final String REORDER_DECISION = """
            IF units -> filter(let qty:IntegerType > 0) -> sum() >= 10
            THEN 'Reorder'
            ELSE 'Stock sufficient'
            ENDIF
            """;

    public static class Order {
        public final String code;
        public final int units;

        public Order(String code, int units) {
            this.code = code;
            this.units = units;
        }
    }

    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration();
        RuleBinding route = rules.compile(ROUTE_ORDER, Order.class);
        for (Order order : List.of(new Order(" vip-101 ", 5), new Order("std-102", 3),
                new Order(null, 2), new Order("VIP-103", 0))) {
            System.out.println(rules.getEvaluator().evaluate(route, order));
        }

        List<Order> batch = List.of(new Order(" ship-b ", 6), new Order("ship-a", 4),
                new Order("SHIP-B", 0), new Order(" hold-c ", -3));
        System.out.println(evaluateBatch(rules, SHIPPING_LABELS, batch));
        System.out.println(evaluateBatch(rules, REORDER_DECISION, batch));
        System.out.println(evaluateBatch(rules, REORDER_DECISION, List.of(new Order("ship-a", 4))));
    }

    private static Object evaluateBatch(RuleConfiguration rules, String rule, List<Order> orders)
            throws Exception {
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", orders);
        return rules.getEvaluator().evaluate(rules.compile(rule, Order.class), data);
    }
}
