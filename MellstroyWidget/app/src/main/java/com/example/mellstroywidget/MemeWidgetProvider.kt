package com.example.mellstroywidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class MemeWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_NEXT =
            "com.example.mellstroywidget.NEXT_MEME"
        private const val PREFS_NAME = "meme_widget_prefs"
        private const val KEY_INDEX = "meme_index_"

        private fun getIndex(context: Context, widgetId: Int): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getInt(KEY_INDEX + widgetId, 0)
                .coerceIn(0, MemeContent.memes.lastIndex)
        }

        private fun saveIndex(context: Context, widgetId: Int, index: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_INDEX + widgetId, index)
                .apply()
        }

        private fun createViews(context: Context, widgetId: Int): RemoteViews {
            val meme = MemeContent.memes[getIndex(context, widgetId)]
            val views = RemoteViews(context.packageName, R.layout.widget_meme)

            views.setImageViewResource(R.id.meme_image, meme.image)
            views.setTextViewText(R.id.meme_caption, meme.caption)

            val intent = Intent(context, MemeWidgetProvider::class.java).apply {
                action = ACTION_NEXT
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                widgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            return views
        }

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            manager.updateAppWidget(widgetId, createViews(context, widgetId))
        }
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { updateWidget(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action != ACTION_NEXT) return

        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val nextIndex = (getIndex(context, widgetId) + 1) % MemeContent.memes.size
        saveIndex(context, widgetId, nextIndex)

        val manager = AppWidgetManager.getInstance(context)
        updateWidget(context, manager, widgetId)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, manager, appWidgetId, newOptions)
        updateWidget(context, manager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        appWidgetIds.forEach { editor.remove(KEY_INDEX + it) }
        editor.apply()
    }

    override fun onRestored(
        context: Context,
        oldWidgetIds: IntArray,
        newWidgetIds: IntArray
    ) {
        super.onRestored(context, oldWidgetIds, newWidgetIds)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        oldWidgetIds.zip(newWidgetIds).forEach { (oldId, newId) ->
            val oldKey = KEY_INDEX + oldId
            val newKey = KEY_INDEX + newId
            val savedIndex = prefs.getInt(oldKey, 0)
            editor.putInt(newKey, savedIndex)
            editor.remove(oldKey)
        }
        editor.apply()
    }
}
