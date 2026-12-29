package com.example.searchengine.engine;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SnippetGenerator {

    private static final int SNIPPET_RADIUS = 95;
    private static final Pattern WORD_PATTERN = Pattern.compile("[a-zA-Z0-9]+");

    public String generate(String content, List<String> queryTokens) {
        if (content == null || content.isBlank()) {
            return "";
        }

        Set<String> querySet = new HashSet<>(queryTokens);
        String excerpt = extractExcerpt(content, querySet);
        return highlightWords(excerpt, querySet);
    }

    private String extractExcerpt(String content, Set<String> querySet) {
        int matchIndex = findFirstMatchIndex(content, querySet);
        if (matchIndex < 0) {
            int end = Math.min(content.length(), SNIPPET_RADIUS * 2);
            return content.substring(0, end) + (end < content.length() ? "..." : "");
        }

        int start = Math.max(0, matchIndex - SNIPPET_RADIUS);
        int end = Math.min(content.length(), matchIndex + SNIPPET_RADIUS);

        // Snap boundaries to spaces so we don't slice words in half
        if (start > 0) {
            int spaceAfterStart = content.indexOf(' ', start);
            if (spaceAfterStart > start && spaceAfterStart < matchIndex) {
                start = spaceAfterStart + 1;
            }
        }
        if (end < content.length()) {
            int spaceBeforeEnd = content.lastIndexOf(' ', end);
            if (spaceBeforeEnd > matchIndex) {
                end = spaceBeforeEnd;
            }
        }

        String prefix = start > 0 ? "..." : "";
        String suffix = end < content.length() ? "..." : "";
        return prefix + content.substring(start, end).trim() + suffix;
    }

    private int findFirstMatchIndex(String content, Set<String> querySet) {
        if (querySet.isEmpty()) {
            return -1;
        }
        Matcher matcher = WORD_PATTERN.matcher(content);
        while (matcher.find()) {
            if (querySet.contains(matcher.group().toLowerCase(Locale.ROOT))) {
                return matcher.start();
            }
        }
        return -1;
    }

    private String highlightWords(String excerpt, Set<String> querySet) {
        StringBuilder out = new StringBuilder();
        Matcher matcher = WORD_PATTERN.matcher(excerpt);
        int lastEnd = 0;

        while (matcher.find()) {
            out.append(escapeHtml(excerpt.substring(lastEnd, matcher.start())));
            String word = matcher.group();
            if (querySet.contains(word.toLowerCase(Locale.ROOT))) {
                out.append("<mark>").append(escapeHtml(word)).append("</mark>");
            } else {
                out.append(escapeHtml(word));
            }
            lastEnd = matcher.end();
        }
        out.append(escapeHtml(excerpt.substring(lastEnd)));
        return out.toString();
    }

    private String escapeHtml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
