package com.withwind.Stars;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

record Search(String query, boolean matchCase) {
    record Hit(int start, int end) {}
    record Result(String text, int count) {}

    Search {
        if (query.isEmpty()) throw new IllegalArgumentException("请输入查找内容");
    }

    private Matcher matcher(String text) {
        int flags = matchCase ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        return Pattern.compile(query, Pattern.LITERAL | flags).matcher(text);
    }

    Hit find(String text, int from, boolean backwards) {
        var matcher = matcher(text);
        if (!backwards) {
            return matcher.find(from) ? new Hit(matcher.start(), matcher.end()) : null;
        }
        Hit last = null;
        while (matcher.find() && matcher.end() <= from) {
            last = new Hit(matcher.start(), matcher.end());
        }
        return last;
    }

    boolean matches(String selection) {
        return selection != null && matcher(selection).matches();
    }

    Result replaceAll(String text, String replacement) {
        var matcher = matcher(text);
        var out = new StringBuilder();
        int count = 0;
        String literal = Matcher.quoteReplacement(replacement);
        while (matcher.find()) {
            matcher.appendReplacement(out, literal);
            count++;
        }
        return new Result(matcher.appendTail(out).toString(), count);
    }
}
