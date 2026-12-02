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
        Meme("Когда сказал, что всё под контролем", R.drawable.meme_01),
        Meme("Ну это уже совсем другая история", R.drawable.meme_02),
        Meme("Главное — уверенность", R.drawable.meme_03),
        Meme("Я всё предусмотрел", R.drawable.meme_01),
        Meme("А что вообще происходит?", R.drawable.meme_02),
        Meme("Это было неожиданно", R.drawable.meme_03)
    )
}
