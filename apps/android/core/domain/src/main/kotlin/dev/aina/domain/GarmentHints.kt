package dev.aina.domain

/** Hand-labelled swatches and garment terms. Neither index learns from user data. */
enum class Shade(val rgb: Int) {
    BLACK(0x202123), CHARCOAL(0x494b50), GREY(0x999b9d), WHITE(0xf8fafb), IVORY(0xeee7d5),
    BEIGE(0xc8b399), BROWN(0x825738), NAVY(0x213255), BLUE(0x447bbf), SKY(0xaccde6),
    SAGE(0x93a995), GREEN(0x3f764d), OLIVE(0x717643), TEAL(0x308886), RED(0xbf3536),
    BURGUNDY(0x782337), PINK(0xe4a2b6), PURPLE(0x805896), YELLOW(0xe0bc33), ORANGE(0xde7536),
}

object GarmentHints {
    private fun grams(word: String) = word.windowed(2).toSet()

    private val examples = mapOf(
        Category.TOP to "shirt shirts tee tshirt sweatshirt hoodie blouse sweater jumper tank polo 셔츠 티셔츠 블라우스 니트 스웨터 후드티 슬리브리스",
        Category.BOTTOM to "pants trousers jeans skirt shorts leggings joggers slacks 바지 팬츠 청바지 스커트 치마 반바지 레깅스 슬랙스",
        Category.OUTER to "coat jacket outerwear blazer parka trench windbreaker raincoat puffer cardigan 코트 재킷 자켓 패딩 아우터 점퍼 바람막이 후드집업 가디건 카디건",
        Category.ONE_PIECE to "dress sundress jumpsuit romper playsuit overalls 드레스 원피스 점프수트",
        Category.SHOES to "shoe shoes sneaker sneakers loafer boots heels sandals trainers slippers flats 신발 스니커즈 운동화 로퍼 부츠 구두 샌들 슬리퍼",
        Category.ACCESSORY to "handbag bag backpack belt cap hat scarf watch necklace bracelet socks 가방 토트백 모자 볼캡 벨트 목도리 스카프 양말 목걸이 시계",
    ).mapValues { (_, text) -> text.split(" ").map(::grams) }

    // Match the full phrase so a half-zip knit is still a top. Denim is
    // a material, so leave classification to the accompanying garment noun.
    private val toteBag = Regex("""(?<![가-힣])토트\s+백(?![가-힣])""")
    private val hoodedZip = Regex("""(?<![가-힣])(?:후드|후디드)\s*집업(?![가-힣])""")

    // Nearest example by Sørensen–Dice similarity. Conflicting item names are ambiguous.
    fun category(name: String): Category? {
        val matches = mutableSetOf<Category>()
        val garments = hoodedZip.replace(name.take(80).lowercase(), "후드집업")
        val normalized = toteBag.replace(garments, "토트백")
        for (word in normalized.split(Regex("[^a-z가-힣]+"))) {
            if (word.length < 2) continue
            val query = grams(word)
            val scores = examples.mapValues { (_, samples) ->
                samples.maxOf { sample -> 2.0 * sample.count { it in query } / (sample.size + query.size) }
            }
            val best = scores.maxBy { it.value }
            if (best.value < .74) continue
            if (scores.any { it.key != best.key && best.value - it.value < .10 }) return null
            matches.add(best.key)
        }
        return matches.singleOrNull()
    }

    internal fun distance(a: Int, b: Int): Int {
        val r = (a shr 16 and 255) - (b shr 16 and 255)
        val g = (a shr 8 and 255) - (b shr 8 and 255)
        val blue = (a and 255) - (b and 255)
        return 2*r*r + 3*g*g + 2*blue*blue
    }

    fun shade(pixels: IntArray, width: Int, height: Int): Shade? =
        GarmentPhotoModel.analyze(pixels, width, height).shade
}
