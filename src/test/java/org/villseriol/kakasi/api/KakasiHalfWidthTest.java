// This software is released into the Public Domain.  See copying.txt for details.
package org.villseriol.kakasi.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


public class KakasiHalfWidthTest {
    private Kakasi kakasi = new Kakasi();

    @BeforeEach
    public void setUp() {
        kakasi.configure(KakasiConstants.ASCII_CONFIG);
    }


    /**
     * Half-width characters are converted without any full-width text before
     * them.
     */
    @ParameterizedTest(name = "''{0}'' should become ''{1}''")
    @CsvSource({
            // Vowels
            "ｱ, a", "ｲ, i", "ｳ, u", "ｴ, e", "ｵ, o",

            // K-group
            "ｶ, ka", "ｷ, ki", "ｸ, ku", "ｹ, ke", "ｺ, ko",

            // S-group
            "ｻ, sa", "ｼ, shi", "ｽ, su", "ｾ, se", "ｿ, so",

            // T-group
            "ﾀ, ta", "ﾁ, chi", "ﾂ, tsu", "ﾃ, te", "ﾄ, to",

            // N-group
            "ﾅ, na", "ﾆ, ni", "ﾇ, nu", "ﾈ, ne", "ﾉ, no",

            // H-group
            "ﾊ, ha", "ﾋ, hi", "ﾌ, fu", "ﾍ, he", "ﾎ, ho",

            // M-group
            "ﾏ, ma", "ﾐ, mi", "ﾑ, mu", "ﾒ, me", "ﾓ, mo",

            // Y-group
            "ﾔ, ya", "ﾕ, yu", "ﾖ, yo",

            // R-group
            "ﾗ, ra", "ﾘ, ri", "ﾙ, ru", "ﾚ, re", "ﾛ, ro",

            // W-group
            "ﾜ, wa", "ｦ, wo", "ﾝ, n",

            // Dakuten (voiced) characters
            "ｶﾞ, ga", "ｷﾞ, gi", "ｸﾞ, gu", "ｹﾞ, ge", "ｺﾞ, go",

            // Handakuten (p-sounds)
            "ﾊﾟ, pa", "ﾋﾟ, pi", "ﾌﾟ, pu", "ﾍﾟ, pe", "ﾎﾟ, po" })
    public void testHalfWidthKatakana(String input, String expected) {
        assertEquals(expected, kakasi.run(input));
    }
}
