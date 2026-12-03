
package com.example.mellstroywidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews

class MemeWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_PLAY =
            "com.example.mellstroywidget.PLAY_ANIMATION"

        private const val PREFS_NAME = "meme_widget_prefs"
        private const val KEY_INDEX = "meme_index_"

        private const val FRAME_COUNT = 218
        private const val FRAME_DELAY = 67L

        private val handler = Handler(Looper.getMainLooper())
        private val animations = mutableMapOf<Int, Runnable>()

        private fun getIndex(context: Context, widgetId: Int): Int {
            val prefs = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE
            )
            return prefs.getInt(KEY_INDEX + widgetId, 0)
                .coerceIn(0, MemeContent.memes.lastIndex)
        }

        private fun createViews(
            context: Context,
            widgetId: Int
        ): RemoteViews {
            val meme = MemeContent.memes[getIndex(context, widgetId)]
            val views = RemoteViews(
                context.packageName,
                R.layout.widget_meme
            )

            views.setImageViewResource(R.id.meme_image, meme.image)
            views.setTextViewText(R.id.meme_caption, meme.caption)

            val intent = Intent(context, MemeWidgetProvider::class.java).apply {
                action = ACTION_PLAY
                putExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    widgetId
                )
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                widgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(
                R.id.widget_root,
                pendingIntent
            )

            return views
        }

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            manager.updateAppWidget(
                widgetId,
                createViews(context, widgetId)
            )
        }

        private fun startAnimation(
            context: Context,
            widgetId: Int
        ) {
            animations[widgetId]?.let {
                handler.removeCallbacks(it)
            }

            val manager = AppWidgetManager.getInstance(context)
            var frame = 1

            val animation = object : Runnable {
                override fun run() {
                    if (frame > FRAME_COUNT) {
                        animations.remove(widgetId)
                        updateWidget(context, manager, widgetId)
                        return
                    }

                    val resourceName =
                        "frame_%03d".format(frame)

                    val resourceId = context.resources.getIdentifier(
                        resourceName,
                        "drawable",
                        context.packageName
                    )

                    if (resourceId == 0) {
                        animations.remove(widgetId)
                        updateWidget(context, manager, widgetId)
                        return
                    }

                    val views = RemoteViews(
                        context.packageName,
                        R.layout.widget_meme
                    )

                    views.setImageViewResource(
                        R.id.meme_image,
                        resourceId
                    )

                    views.setTextViewText(
                        R.id.meme_caption,
                        ""
                    )

                    val intent = Intent(
                        context,
                        MemeWidgetProvider::class.java
                    ).apply {
                        action = ACTION_PLAY
                        putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                            widgetId
                        )
                    }

                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_IMMUTABLE
                    )

                    views.setOnClickPendingIntent(
                        R.id.widget_root,
                        pendingIntent
                    )

                    manager.updateAppWidget(widgetId, views)

                    frame++
                    handler.postDelayed(this, FRAME_DELAY)
                }
            }

            animations[widgetId] = animation
            animation.run()
        }
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach {
            updateWidget(context, manager, it)
        }
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        super.onReceive(context, intent)

        if (intent.action != ACTION_PLAY) return

        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        startAnimation(context, widgetId)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(
            context, manager, appWidgetId, newOptions
        )
        updateWidget(context, manager, appWidgetId)
    }

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray
    ) {
        super.onDeleted(context, appWidgetIds)

        appWidgetIds.forEach { widgetId ->
            animations[widgetId]?.let {
                handler.removeCallbacks(it)
            }
            animations.remove(widgetId)
        }

        val editor = context.getSharedPreferences(
            PREFS_NAME, Context.MODE_PRIVATE
        ).edit()

        appWidgetIds.forEach {
            editor.remove(KEY_INDEX + it)
        }

        editor.apply()
    }
}
