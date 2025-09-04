package com.doroob.usyc;


import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/**
 * Implementation of App Widget functionality.
 */
public class Work_Widget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        final int N = appWidgetIds.length;
        // There may be multiple widgets active, so update all of them
        for (int i = 0; i < N; i++) {
            SharedPreferences date = context.getSharedPreferences("data", Context.MODE_PRIVATE);
            SharedPreferences.Editor edData = date.edit();
            edData.putInt("data", appWidgetIds[i]);
            edData.apply();
            int appWidgetId = appWidgetIds[i];
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.work__widget);
            SharedPreferences work = context.getSharedPreferences("work", Context.MODE_PRIVATE);
            SharedPreferences mute = context.getSharedPreferences("mode_mute", Context.MODE_PRIVATE);

            if (work.getBoolean("work", true)) {
                views.setImageViewResource(R.id.word_wid, R.drawable.on);
            } else views.setImageViewResource(R.id.word_wid, R.drawable.off);


            if (mute.getInt("mode_mute", 1) == 1) {
                views.setImageViewResource(R.id.mute_wid, R.drawable.onmute);
            } else views.setImageViewResource(R.id.mute_wid, R.drawable.offmute);


            Intent ToWork = new Intent(context, WorkRes.class);
            PendingIntent ToWorkPend = PendingIntent.getBroadcast(context, 0, ToWork, 0);
            views.setOnClickPendingIntent(R.id.word_wid, ToWorkPend);


            Intent ToMute = new Intent(context, MuteRes.class);
            PendingIntent ToMutePend = PendingIntent.getBroadcast(context, 0, ToMute, 0);
            views.setOnClickPendingIntent(R.id.mute_wid, ToMutePend);

            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}

