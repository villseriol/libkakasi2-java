// This software is released into the Public Domain.  See copying.txt for details.
package org.villseriol.kakasi.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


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
    @Test
    public void testHalfWidthKatakana() {
        // Vowels
        assertEquals("a", kakasi.run("ｱ"));
        assertEquals("i", kakasi.run("ｲ"));
        assertEquals("u", kakasi.run("ｳ"));
        assertEquals("e", kakasi.run("ｴ"));
        assertEquals("o", kakasi.run("ｵ"));

        // K-group
        assertEquals("ka", kakasi.run("ｶ"));
        assertEquals("ki", kakasi.run("ｷ"));
        assertEquals("ku", kakasi.run("ｸ"));
        assertEquals("ke", kakasi.run("ｹ"));
        assertEquals("ko", kakasi.run("ｺ"));

        // S-group
        assertEquals("sa", kakasi.run("ｻ"));
        assertEquals("shi", kakasi.run("ｼ"));
        assertEquals("su", kakasi.run("ｽ"));
        assertEquals("se", kakasi.run("ｾ"));
        assertEquals("so", kakasi.run("ｿ"));

        // T-group
        assertEquals("ta", kakasi.run("ﾀ"));
        assertEquals("chi", kakasi.run("ﾁ"));
        assertEquals("tsu", kakasi.run("ﾂ"));
        assertEquals("te", kakasi.run("ﾃ"));
        assertEquals("to", kakasi.run("ﾄ"));

        // N-group
        assertEquals("na", kakasi.run("ﾅ"));
        assertEquals("ni", kakasi.run("ﾆ"));
        assertEquals("nu", kakasi.run("ﾇ"));
        assertEquals("ne", kakasi.run("ﾈ"));
        assertEquals("no", kakasi.run("ﾉ"));

        // H-group
        assertEquals("ha", kakasi.run("ﾊ"));
        assertEquals("hi", kakasi.run("ﾋ"));
        assertEquals("fu", kakasi.run("ﾌ"));
        assertEquals("he", kakasi.run("ﾍ"));
        assertEquals("ho", kakasi.run("ﾎ"));

        // M-group
        assertEquals("ma", kakasi.run("ﾏ"));
        assertEquals("mi", kakasi.run("ﾐ"));
        assertEquals("mu", kakasi.run("ﾑ"));
        assertEquals("me", kakasi.run("ﾒ"));
        assertEquals("mo", kakasi.run("ﾓ"));

        // Y-group
        assertEquals("ya", kakasi.run("ﾔ"));
        assertEquals("yu", kakasi.run("ﾕ"));
        assertEquals("yo", kakasi.run("ﾖ"));

        // R-group
        assertEquals("ra", kakasi.run("ﾗ"));
        assertEquals("ri", kakasi.run("ﾘ"));
        assertEquals("ru", kakasi.run("ﾙ"));
        assertEquals("re", kakasi.run("ﾚ"));
        assertEquals("ro", kakasi.run("ﾛ"));

        // W-group
        assertEquals("wa", kakasi.run("ﾜ"));
        assertEquals("wo", kakasi.run("ｦ"));
        assertEquals("n", kakasi.run("ﾝ"));

        // Dakuten (voiced) characters
        assertEquals("ga", kakasi.run("ｶﾞ"));
        assertEquals("gi", kakasi.run("ｷﾞ"));
        assertEquals("gu", kakasi.run("ｸﾞ"));
        assertEquals("ge", kakasi.run("ｹﾞ"));
        assertEquals("go", kakasi.run("ｺﾞ"));

        // Handakuten (p-sounds)
        assertEquals("pa", kakasi.run("ﾊﾟ"));
        assertEquals("pi", kakasi.run("ﾋﾟ"));
        assertEquals("pu", kakasi.run("ﾌﾟ"));
        assertEquals("pe", kakasi.run("ﾍﾟ"));
        assertEquals("po", kakasi.run("ﾎﾟ"));
    }
}
