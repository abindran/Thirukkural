package org.uyil.thirukkural.colors

import kotlin.test.Test
import kotlin.test.assertEquals

class ShadesTest {
    @Test
    fun matchesAntDesignInLightMode() {
        val expected = mapOf(
            ColorTheme.Red to "#fff1f0 #ffccc7 #ffa39e #ff7875 #ff4d4f #f5222d #cf1322 #a8071a #820014 #5c0011",
            ColorTheme.Gold to "#fffbe6 #fff1b8 #ffe58f #ffd666 #ffc53d #faad14 #d48806 #ad6800 #874d00 #613400",
            ColorTheme.Lime to "#fcffe6 #f4ffb8 #eaff8f #d3f261 #bae637 #a0d911 #7cb305 #5b8c00 #3f6600 #254000",
            ColorTheme.Cyan to "#e6fffb #b5f5ec #87e8de #5cdbd3 #36cfc9 #13c2c2 #08979c #006d75 #00474f #002329",
            ColorTheme.GeekBlue to "#f0f5ff #d6e4ff #adc6ff #85a5ff #597ef7 #2f54eb #1d39c4 #10239e #061178 #030852",
            ColorTheme.Magenta to "#fff0f6 #ffd6e7 #ffadd2 #ff85c0 #f759ab #eb2f96 #c41d7f #9e1068 #780650 #520339",
        )

        expected.forEach { (theme, shades) -> assertEquals(shades, generateShades(theme.seed, isDark = false).joinToString(" ")) }
    }

    @Test
    fun matchesAntDesignInDarkMode() {
        val expected = mapOf(
            ColorTheme.Red to "#2a1215 #431418 #58181c #791a1f #a61d24 #d32029 #e84749 #f37370 #f89f9a #fac8c3",
            ColorTheme.Gold to "#2b2111 #443111 #594214 #7c5914 #aa7714 #d89614 #e8b339 #f3cc62 #f8df8b #faedb5",
            ColorTheme.Lime to "#1f2611 #2e3c10 #3e4f13 #536d13 #6f9412 #8bbb11 #a9d134 #c9e75d #e4f88b #f0fab5",
            ColorTheme.Cyan to "#112123 #113536 #144848 #146262 #138585 #13a8a8 #33bcb7 #58d1c9 #84e2d8 #b2f1e8",
            ColorTheme.GeekBlue to "#131629 #161d40 #1c2755 #203175 #263ea0 #2b4acb #5273e0 #7f9ef3 #a8c1f8 #d2e0fa",
            ColorTheme.Magenta to "#291321 #40162f #551c3b #75204f #a02669 #cb2b83 #e0529c #f37fb7 #f8a8cc #fad2e3",
        )

        expected.forEach { (theme, shades) -> assertEquals(shades, generateShades(theme.seed, isDark = true).joinToString(" ")) }
    }
}
