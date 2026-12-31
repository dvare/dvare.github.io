import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Check the actual snippets rendered in index.html against the sample model. */
public class CheckExamples {
    private static final Pattern ARTICLE = Pattern.compile("<article id=\"([^\"]+)\"( data-version=\"(?:4\\.1|preview)\")?>(.*?)</article>", Pattern.DOTALL);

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
        boolean preview = args.length == 1 && "preview".equals(args[0]);
        boolean includeUpcoming = preview || args.length == 1 && "4.1".equals(args[0]);
        Matcher articles = ARTICLE.matcher(Files.readString(Path.of("index.html")));
        int checked = 0;
        while (articles.find()) {
            String id = articles.group(1);
            boolean upcoming = articles.group(2) != null;
            boolean language = upcoming && articles.group(2).contains("preview");
            String article = articles.group(3);
            if (!article.contains("class=\"example-input\"><strong>Input</strong>")
                    || !article.contains("class=\"output\"><strong>Output</strong>")) {
                throw new AssertionError(id + " needs a visible input and output");
            }
            if ((language && !preview) || (upcoming && !includeUpcoming)) {
                continue;
            }
            String expression = text(article.substring(article.indexOf("<pre>")), "code");
            String expected = text(article, "samp");
            if (expected.equals("Current date")) {
                expected = LocalDate.now().toString();
            }
            Object result;
            if (language) {
                result = article.contains(">Batch<") ? AggregationExamples.run(expression) : LanguageExamples.run(expression);
            } else if (upcoming) {
                result = AggregationExamples.run(expression);
            } else if (id.equals("function")) {
                result = OrderFunctions.run(expression);
            } else {
                result = Order.run(expression, article.contains(">Batch<"));
            }
            String actual = result instanceof String ? "'" + result + "'" : String.valueOf(result);
            if (!expected.equals(actual)) {
                throw new AssertionError(id + " expected " + expected + " but got " + actual);
            }
            checked++;
        }
        if (checked != (preview ? 160 : includeUpcoming ? 118 : 109)) {
            throw new AssertionError("Unexpected example count " + checked);
        }
        System.out.println(checked + " examples passed");
    }
}
