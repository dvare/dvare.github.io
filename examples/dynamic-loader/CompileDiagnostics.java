import org.dvare.dynamic.compiler.CompilerDiagnostic;
import org.dvare.dynamic.compiler.DynamicCompiler;
import org.dvare.dynamic.exceptions.DynamicCompilerException;

public class CompileDiagnostics {
    public static void main(String[] args) throws Exception {
        try (DynamicCompiler compiler = new DynamicCompiler()) {
            compiler.addSource("Broken", "public class Broken {\n    int value = ;\n}");
            compiler.build();
        } catch (DynamicCompilerException error) {
            for (CompilerDiagnostic problem : error.getDiagnostics()) {
                System.out.printf("%s %s:%d:%d %s%n", problem.kind(), problem.source(),
                        problem.line(), problem.column(), problem.message());
            }
        }
    }
}
