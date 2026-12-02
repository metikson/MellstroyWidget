
# Mellstroy Widget

Неофициальный фанатский Android-виджет на Kotlin. Проект не заявляет о связи с Андреем Буримом.

## Возможности
- Нажатие на виджет переключает мем.
- У каждого экземпляра виджета своё сохранённое состояние.
- Состояние хранится в SharedPreferences.
- Работает офлайн.
- Нет фонового периодического обновления.

## Требования
- Android Studio с Android SDK 36
- JDK 17
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- Kotlin 2.2.21
- Минимальная версия Android: API 23

## Открытие
Открой папку `MellstroyWidget` через Android Studio и дождись Gradle Sync.
Если Android Studio сообщит об отсутствии Gradle Wrapper JAR, сгенерируй wrapper из терминала при установленном Gradle 8.13:
`gradle wrapper --gradle-version 8.13`

## Сборка
В Android Studio: Build -> Build Bundle(s) / APK(s) -> Build APK(s).

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Установка и добавление виджета
1. Установи APK на телефон.
2. На главном экране зажми пустое место.
3. Открой «Виджеты».
4. Найди Mellstroy Meme и перетащи на экран.
5. Нажимай на виджет для смены мемов; размер можно менять, если лаунчер поддерживает изменение размера.

## Замена заглушек своими изображениями
Положи файлы в `app/src/main/res/drawable-nodpi/`:
- `meme_01.png` или `meme_01.webp`
- `meme_02.png` или `meme_02.webp`
- `meme_03.png` или `meme_03.webp`

Удаляй соответствующие XML-заглушки из `app/src/main/res/drawable/`, чтобы не было конфликта имён.
Подписи и соответствие изображений меняются в `MemeContent.kt`.

## Ограничения
Это классический App Widget на RemoteViews. Размеры зависят от лаунчера. Автообновление отключено; обновление происходит по нажатию. Реальная сборка должна быть проверена в Android Studio на установленном Android SDK.



## Сборка APK через GitHub Actions (без Android Studio)
1. Создай репозиторий на GitHub.
2. Загрузи в него всё содержимое этой папки, включая скрытую папку `.github`.
3. Открой вкладку Actions и выбери workflow `Build Android APK`.
4. Нажми `Run workflow` (если workflow не запустился автоматически после загрузки).
5. После завершения открой запуск workflow, найди раздел Artifacts и скачай `MellstroyWidget-debug-apk`.
6. Распакуй скачанный artifact ZIP — внутри будет `app-debug.apk`.

GitHub Actions собирает APK в облаке; для этого способа локально Android Studio не нужна.
