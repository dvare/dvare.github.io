import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Check the actual snippets rendered in index.html against the sample model. */
public class CheckExamples {
    private static final Pattern ARTICLE = Pattern.compile("<article id=\"([^\"]+)\">(.*?)</article>", Pattern.DOTALL);

    private static String text(String html, String tag) {
        int start = html.indexOf("<" + tag + ">");
        int end = html.indexOf("</" + tag + ">");
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("Missing " + tag + " in " + html);
        }
        return html.substring(start + tag.length() + 2, end)
                .replace("&gt;", ">").replace("&lt;", "<").replace("&amp;", "&");
    }

    public static void main(String[] args) throws Exception {
        boolean release = args.length == 1 && "release".equals(args[0]);
        Matcher articles = ARTICLE.matcher(Files.readString(Path.of("index.html")));
        int checked = 0;
        while (articles.find()) {
            String id = articles.group(1);
            String article = articles.group(2);
            if (!article.contains("class=\"example-input\"><strong>Input</strong>")
                    || !article.contains("class=\"output\"><strong>Output</strong>")) {
                throw new AssertionError(id + " needs a visible input and output");
            }
            if (release && article.contains("Source build")) {
                continue;
            }
            String expression = text(article.substring(article.indexOf("<pre>")), "code");
            String expected = text(article, "samp");
            if (expected.equals("Current date")) {
                expected = LocalDate.now().toString();
            }
            Object result = id.equals("function")
                    ? OrderFunctions.run(expression)
                    : Order.run(expression, article.contains(">Batch<"));
            String actual = result instanceof String ? "'" + result + "'" : String.valueOf(result);
            if (!expected.equals(actual)) {
                throw new AssertionError(id + " expected " + expected + " but got " + actual);
            }
            checked++;
        }
        if (checked != (release ? 80 : 104)) {
            throw new AssertionError("Unexpected example count " + checked);
        }
        System.out.println(checked + " examples passed");
    }
}
