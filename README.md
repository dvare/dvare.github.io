# Dvare documentation

GitHub Pages serves the repository root. Run `python3 -m http.server 8000` here and visit <http://localhost:8000/>. No frontend build is required.

- Edit the guide and reference in `index.html`. Preserve fragment IDs for shared links.
- Each operation article contains a rule, a result and optional **Batch** and **Source build** labels. Start with [FirstRule.java](examples/FirstRule.java) for explicit variable types. [Order.java](examples/Order.java) maps a class for single and batch examples. Only the function example uses [OrderFunctions.java](examples/OrderFunctions.java). The article for the unimplemented join operation shows a Java alternative.
- The reference follows [OperationType at 3ba7070](https://github.com/dvare/dvare-framework/blob/3ba70706494f6acb959f6a5eacd2e804aa4a5e31/src/main/java/org/dvare/expression/operation/OperationType.java). Update the source revision and example counts when adding operations.

## Verify the examples

Use JDK 21. Set `CP` to the framework JAR and its runtime dependencies, separated by colons on Linux or macOS. For example, use the Maven Central 3.0 JAR with Commons Lang 3.10 and SLF4J API. Run from the repository root.

```sh
out=$(mktemp -d)
javac -cp "$CP" -d "$out" examples/*.java _tools/CheckExamples.java
java -cp "$out:$CP" FirstRule
java -cp "$out:$CP" OrderFunctions
java -cp "$out:$CP" Order "units -> sum()" batch
java -cp "$out:$CP" CheckExamples release
```

For the source build, use the JAR from the pinned revision and its dependencies, recompile and run `CheckExamples source` instead. The checker reads the first code block and the sample result in each reference article. Run it only on trusted changes since expressions can invoke Java methods.

Check the sidebar, search shortcut, copy buttons and installation tabs on both desktop and mobile before publishing.

### Dynamic Loader example

[CompileGreeting.java](examples/dynamic-loader/CompileGreeting.java) is independent of the rule examples. Set `LOADER_CP` to the Dynamic Loader JAR and its runtime dependencies. Run the example from the repository root with a JDK.

```sh
java -cp "$LOADER_CP" examples/dynamic-loader/CompileGreeting.java
```

The example prints `Hello, Dvare!`.
