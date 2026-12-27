import org.dvare.binding.data.InstancesBinding;
import org.dvare.config.RuleConfiguration;

import java.util.List;

public class EmployeeTuples {
    public record Employee(Integer id, String name, Integer salary, String department, Boolean active) {}

    public static void main(String[] args) throws Exception {
        RuleConfiguration rules = new RuleConfiguration();
        InstancesBinding data = new InstancesBinding();
        data.addInstance("self", List.of(
                new Employee(1, "Hammad", 8000, "IT", true),
                new Employee(2, "Ali", 5000, "HR", true),
                new Employee(3, "Ahmed", 9500, "IT", true),
                new Employee(4, "Sarah", 7000, "IT", false)));

        String eligible = """
                TupleList(id, name, salary, department, active, salary * 12 AS annualSalary)
                    -> filter(department = 'IT' and active = true)
                    -> sort(annualSalary DESC, name ASC)
                """;
        print(rules, data, eligible + " -> first() -> get('name')");
        print(rules, data, eligible + " -> last() -> get('name')");
        print(rules, data, eligible + " -> getRow(2) -> get('salary')");
        print(rules, data, "TupleList(id, name) -> hasRow(toTuple(id, name))");
        print(rules, data, eligible + " -> keys()");
        print(rules, data, eligible + " -> values()");
        print(rules, data, eligible + " -> select(salary)");
        print(rules, data, eligible + " -> select(salary) -> sum()");
        print(rules, data, """
                def tmp.employees:TupleListType := %s;
                def tmp.employee:TupleType := tmp.employees -> first();
                IF tmp.employee.salary > 9000 THEN tmp.employee.name ELSE 'Below threshold' ENDIF
                """.formatted(eligible));
    }

    private static void print(RuleConfiguration rules, InstancesBinding data, String rule) throws Exception {
        System.out.println(rules.getEvaluator().evaluate(rules.compile(rule, Employee.class), data));
    }
}
