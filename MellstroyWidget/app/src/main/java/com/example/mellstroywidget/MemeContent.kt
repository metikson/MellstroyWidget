package com.example.mellstroywidget

data class Meme(
    val caption: String,
    val image: Int
)

/**
 * Меняй подписи и изображения только здесь.
 * Для своих фотографий положи PNG/WebP в app/src/main/res/drawable-nodpi/
 * и укажи имя ресурса без расширения, например R.drawable.meme_01.
 */
object MemeContent {
    val memes = listOf(
        Meme("ОМАЙГАД", R.drawable.meme_01),
        Meme("Я УЖЕ КРАСНЫЙ", R.drawable.meme_02),
        Meme("СПАСИБО ХОРОШО", R.drawable.meme_03),
        Meme("НЕ,ЕЩЁ ПОСИДИМ,ЕЩЁ ПОСИДИМ", R.drawable.meme_01),
        Meme("А что вообще происходит?", R.drawable.meme_02),
        Meme("Это было неожиданно", R.drawable.meme_03)
    )
}
