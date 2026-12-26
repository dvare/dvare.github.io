import java.util.List;
import org.dvare.binding.data.InstancesBinding;
import org.dvare.binding.rule.RuleBinding;
import org.dvare.config.RuleConfiguration;

public class OrderWorkflows {
    public static final String ROUTE_ORDER = """
            IF code -> isBlank() or units <= 0
                or code -> trim() -> toUpperCase() -> endsWith('-HOLD') THEN 'Manual review'
            ELSE IF code -> trim() -> toUpperCase() -> startsWith('VIP-') and units >= 5
            THEN 'Priority'
            ELSE 'Standard'
            ENDIF
            """;

    public static final String DISPATCH_ORDER = """
            IF code -> trim() -> toUpperCase() -> startsWith('VIP-') THEN
                IF units between [5,9] THEN 'Express dispatch'
                ELSE IF units >= 10 THEN 'Bulk dispatch'
                ELSE 'Scheduled dispatch'
                ENDIF
            ELSE 'Standard dispatch'
            ENDIF
            """;

    public static final String SHIPPING_LABELS = """
            code -> map(let item:StringType -> trim() -> toUpperCase() -> replace(' ', '-'))
                 -> filter(let item:StringType -> startsWith('SHIP-'))
                 -> distinct() -> sort()
            """;

    public static final String MANIFEST_FIRST_LABEL = """
            IF labels -> isEmpty() THEN 'No labels'
            ELSE (labels -> first() -> prepend('First label: '))
            ENDIF
            """;

    public static final String MANIFEST_COUNT = "labels -> size() -> toString() -> prepend('Label count: ') -> append('.')";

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
                new Order(null, 2), new Order("VIP-103", 0), new Order("VIP-103-HOLD", 5))) {
            System.out.println(rules.getEvaluator().evaluate(route, order));
        }

        RuleBinding dispatch = rules.compile(DISPATCH_ORDER, Order.class);
        for (Order order : List.of(new Order(" vip-101 ", 5), new Order(" vip-101 ", 4),
                new Order("vip-104", 10), new Order("std-102", 5), new Order("std-102", 4))) {
            System.out.println(rules.getEvaluator().evaluate(dispatch, order));
        }

        List<Order> batch = List.of(new Order(" ship b ", 6), new Order("ship-a", 4),
                new Order("SHIP-B", 0), new Order(" hold-c ", -3));
        List<?> labels = (List<?>) evaluateBatch(rules, SHIPPING_LABELS, batch);
        System.out.println(labels);
        Manifest manifest = new Manifest(labels.stream().map(String.class::cast).toList());
        System.out.println(rules.evaluate(MANIFEST_FIRST_LABEL, manifest));
        System.out.println(rules.evaluate(MANIFEST_COUNT, manifest));
        System.out.println(evaluateBatch(rules, REORDER_DECISION, batch));
        System.out.println(evaluateBatch(rules, REORDER_DECISION, List.of(new Order("ship-a", 4))));
    }

    private static Object evaluateBatch(RuleConfiguration rules, String rule, List<Order> orders)
            throws Exception {
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", orders);
        return rules.getEvaluator().evaluate(rules.compile(rule, Order.class), data);
    }

    public static class Manifest {
        public final String[] labels;

        public Manifest(List<String> labels) {
            this.labels = labels.toArray(String[]::new);
        }
    }
}
