// This software is released into the Public Domain.  See copying.txt for details.
package org.villseriol.kakasi.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


public class KakasiPunctuationTest {
    private Kakasi kakasi = new Kakasi();

    @BeforeEach
    public void setUp() {
        kakasi.configure(KakasiConstants.ASCII_CONFIG);
    }


    @ParameterizedTest(name = "''{0}'' should become ''{1}''")
    @CsvSource({
            // Middle dots
            "・, .", "･, .", "•, ?",

            // Angle brackets
            "〈, <", "《, <<", "〉, >", "》, >>",

            // Quotes
            "”, \"", "“, \"", "″, \"", "゛, \"", "ﾞ, \"", "ﾟ, (maru)", "ʻ, ?",

            // Dash
            "–, ?",

            // Private use characters
            "\uF083, ?", "\uE62A, ?" })
    public void testPunctuation(String input, String expected) {
        assertEquals(expected, kakasi.run(input));
    }
}
