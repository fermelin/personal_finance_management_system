package ru.vadim.finance.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenizerTest {

    @Test
    void shouldSplitTokensWithQuotes() {
        var tokens = Tokenizer.tokenize("expense \"Коммунальные услуги\" 2500 \"за январь\"");
        assertEquals(4, tokens.size());
        assertEquals("expense", tokens.get(0));
        assertEquals("Коммунальные услуги", tokens.get(1));
        assertEquals("2500", tokens.get(2));
        assertEquals("за январь", tokens.get(3));
    }

    @Test
    void shouldSplitSimpleTokens() {
        var tokens = Tokenizer.tokenize("stats");
        assertEquals(1, tokens.size());
        assertEquals("stats", tokens.get(0));
    }
}
