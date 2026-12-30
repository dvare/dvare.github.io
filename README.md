# Dvare documentation

GitHub Pages serves the repository root. Run `python3 -m http.server 8000` here and visit <http://localhost:8000/>. No frontend build is required.

- Edit the guide and reference in `index.html`. Preserve fragment IDs for shared links.
- Each operation article contains an input, a rule, an expected result and a **Batch** label when needed. Start with [FirstRule.java](examples/FirstRule.java) for explicit variable types. [Order.java](examples/Order.java) maps a class for single and batch examples. Only the function example uses [OrderFunctions.java](examples/OrderFunctions.java).
- Examples for an upcoming version are marked in the reference. The main reference follows [Dvare Framework 4.0](https://central.sonatype.com/artifact/org.dvare/dvare-framework/4.0). Update the example count when adding operations.

## Verify the examples

Use JDK 17 or later. Set `CP` to the Maven Central `dvare-framework-4.0.jar` and its runtime dependency, SLF4J API. Separate paths with colons on Linux or macOS. Run from the repository root.

```sh
out=$(mktemp -d)
javac -cp "$CP" -d "$out" examples/*.java _tools/CheckExamples.java
java -cp "$out:$CP" FirstRule
java -cp "$out:$CP" OrderFunctions
java -cp "$out:$CP" Order "units -> sum()" batch
java -cp "$out:$CP" CheckExamples
```

The checker supports three sets of examples.

| Command | Required framework | Examples |
| --- | --- | ---: |
| `CheckExamples` | 4.0 | 109 |
| `CheckExamples 4.1` | 4.1 with aggregations | 118 |
| `CheckExamples preview` | 4.1 with framework PRs #94–98 and #100–104 | 160 |

[LanguageExamples.java](examples/LanguageExamples.java) uses an order with three units, code A12 and a customer whose address is missing. With the preview classes on the classpath, run a single example with `java -cp "$out:$CP" LanguageExamples "def total := units * 10; total"`. It prints `30`.

With the combined preview build, run `java -cp "$out:$CP" examples/preview/InspectRule.java` to verify the inspection and parser diagnostic examples separately.

The checker reads the first code block and the sample result in each reference article. Run it only on trusted changes since expressions can invoke Java methods.

Check the sidebar, search shortcut, copy buttons and installation tabs on both desktop and mobile before publishing.

### Dynamic Loader example

[CompileGreeting.java](examples/dynamic-loader/CompileGreeting.java) is independent of the rule examples. Set `LOADER_CP` to the Dynamic Loader JAR and its runtime dependencies. Run the example from the repository root with a JDK.

```sh
java -cp "$LOADER_CP" examples/dynamic-loader/CompileGreeting.java
```

The example prints `Hello, Dvare!`.
