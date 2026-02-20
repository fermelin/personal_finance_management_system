package ru.vadim.finance.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Разбор строки на токены с поддержкой кавычек:
 * income "Коммунальные услуги" 2500 "за январь"
 */
public final class Tokenizer {

    private Tokenizer() {}

    public static List<String> tokenize(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                inQuotes = !inQuotes;
                continue;
            }

            if (!inQuotes && Character.isWhitespace(ch)) {
                if (!cur.isEmpty()) {
                    out.add(cur.toString());
                    cur.setLength(0);
                }
                continue;
            }

            cur.append(ch);
        }

        if (!cur.isEmpty()) {
            out.add(cur.toString());
        }

        return out;
    }
}
