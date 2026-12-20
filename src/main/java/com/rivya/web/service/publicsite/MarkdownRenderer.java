package com.rivya.web.service.publicsite;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small, safe Markdown converter for CMS content.
 * Supports: ##/###/#### headings, paragraphs, "- " bullet and "1. " numbered lists,
 * **bold**, *italic*, `code`, [links](https://...), "> " notes and | pipe | tables |.
 * Everything typed by editors is HTML-escaped first, so CMS content can never inject scripts.
 * {{setting_key}} tokens are replaced with (escaped) website settings.
 */
public final class MarkdownRenderer {

    private static final Pattern HEADING = Pattern.compile("^(#{2,4})\\s+(.*)$");
    private static final Pattern BULLET = Pattern.compile("^\\s*[-*]\\s+(.*)$");
    private static final Pattern NUMBERED = Pattern.compile("^\\s*\\d+[.)]\\s+(.*)$");
    private static final Pattern BLOCK_START = Pattern.compile("^(#{2,4}\\s|\\s*[-*]\\s|\\s*\\d+[.)]\\s|\\||>)");
    private static final Pattern CODE = Pattern.compile("`([^`]+)`");
    private static final Pattern BOLD = Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final Pattern ITALIC = Pattern.compile("(?<![*\\w])\\*(?!\\s)(.+?)(?<!\\s)\\*(?![*\\w])");
    private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)\\]\\(([^)\\s]+)\\)");
    private static final Pattern TOKEN = Pattern.compile("\\{\\{\\s*([a-z0-9_]+)\\s*\\}\\}");
    private static final Pattern SAFE_HREF = Pattern.compile("^(https?://|/|mailto:|tel:|#).*", Pattern.CASE_INSENSITIVE);

    private MarkdownRenderer() {}

    public static String render(String src, Map<String, String> settings, String baseUrl) {
        if (src == null || src.isBlank()) {
            return "";
        }
        String[] lines = src.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        List<String> out = new ArrayList<>();
        int i = 0;
        int n = lines.length;
        while (i < n) {
            String line = stripEnd(lines[i]);
            if (line.isBlank()) {
                i++;
                continue;
            }
            Matcher m = HEADING.matcher(line);
            if (m.matches()) {
                int lvl = m.group(1).length();
                out.add("<h" + lvl + ">" + inline(m.group(2), baseUrl) + "</h" + lvl + ">");
                i++;
                continue;
            }
            if (BULLET.matcher(line).matches() || NUMBERED.matcher(line).matches()) {
                boolean ordered = NUMBERED.matcher(line).matches();
                Pattern p = ordered ? NUMBERED : BULLET;
                StringBuilder sb = new StringBuilder(ordered ? "<ol>" : "<ul>");
                Matcher lm;
                while (i < n && (lm = p.matcher(stripEnd(lines[i]))).matches()) {
                    sb.append("<li>").append(inline(lm.group(1), baseUrl)).append("</li>");
                    i++;
                }
                out.add(sb.append(ordered ? "</ol>" : "</ul>").toString());
                continue;
            }
            if (line.trim().startsWith("|")) {
                List<String> rows = new ArrayList<>();
                while (i < n && lines[i].trim().startsWith("|")) {
                    rows.add(lines[i].trim());
                    i++;
                }
                out.add(table(rows, baseUrl));
                continue;
            }
            if (line.startsWith(">")) {
                List<String> buf = new ArrayList<>();
                while (i < n && stripEnd(lines[i]).startsWith(">")) {
                    buf.add(stripEnd(lines[i]).substring(1).trim());
                    i++;
                }
                out.add("<div class=\"notice\"><p>" + inline(String.join(" ", buf), baseUrl) + "</p></div>");
                continue;
            }
            List<String> buf = new ArrayList<>();
            while (i < n && !lines[i].isBlank() && !BLOCK_START.matcher(lines[i]).find()) {
                buf.add(inline(lines[i].trim(), baseUrl));
                i++;
            }
            out.add("<p>" + String.join("<br>", buf) + "</p>");
        }
        return replaceTokens(String.join("\n", out), settings);
    }

    /** Replace {{key}} with the escaped setting value. Works on already-escaped HTML. */
    public static String replaceTokens(String html, Map<String, String> settings) {
        if (settings == null) {
            return html;
        }
        Matcher m = TOKEN.matcher(html);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String v = settings.getOrDefault(m.group(1), "[" + m.group(1) + "]");
            m.appendReplacement(sb, Matcher.quoteReplacement(escape(v)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Plain-text token replacement (for meta descriptions). */
    public static String replaceTokensPlain(String text, Map<String, String> settings) {
        if (text == null) {
            return "";
        }
        Matcher m = TOKEN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(settings.getOrDefault(m.group(1), "")));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String inline(String text, String baseUrl) {
        String t = escape(text);
        t = CODE.matcher(t).replaceAll("<code>$1</code>");
        t = BOLD.matcher(t).replaceAll("<strong>$1</strong>");
        t = ITALIC.matcher(t).replaceAll("<em>$1</em>");
        Matcher m = LINK.matcher(t);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String label = m.group(1);
            String href = m.group(2).replace("&amp;", "&");
            String rep;
            if (!SAFE_HREF.matcher(href).matches()) {
                rep = label;
            } else {
                boolean external = href.matches("(?i)^https?://.*") && (baseUrl == null || baseUrl.isEmpty() || !href.startsWith(baseUrl));
                rep = "<a href=\"" + escape(href) + "\"" + (external ? " class=\"ext\" rel=\"noopener\"" : "") + ">" + label + "</a>";
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(rep));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String table(List<String> rows, String baseUrl) {
        List<String> head = cells(rows.remove(0));
        if (!rows.isEmpty() && rows.get(0).matches("^\\|?\\s*:?-{2,}.*")) {
            rows.remove(0);
        }
        StringBuilder sb = new StringBuilder("<div class=\"table-wrap\"><table><thead><tr>");
        for (String c : head) {
            sb.append("<th scope=\"col\">").append(inline(c, baseUrl)).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        for (String r : rows) {
            sb.append("<tr>");
            for (String c : cells(r)) {
                sb.append("<td>").append(inline(c, baseUrl)).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</tbody></table></div>").toString();
    }

    private static List<String> cells(String row) {
        String r = row.trim();
        if (r.startsWith("|")) {
            r = r.substring(1);
        }
        if (r.endsWith("|")) {
            r = r.substring(0, r.length() - 1);
        }
        List<String> out = new ArrayList<>();
        for (String c : r.split("\\|", -1)) {
            out.add(c.trim());
        }
        return out;
    }

    private static String stripEnd(String s) {
        return s.replaceAll("\\s+$", "");
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
