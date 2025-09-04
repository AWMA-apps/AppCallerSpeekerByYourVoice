package com.doroob.usyc;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

public class WorkRes extends BroadcastReceiver {

    Work_Widget work_widget;

    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO: This method is called when the BroadcastReceiver is receiving
        // an Intent broadcast.
        SharedPreferences Work = context.getSharedPreferences("work", Context.MODE_PRIVATE);

        SharedPreferences.Editor editor = Work.edit();
        editor.putBoolean("work", !Work.getBoolean("work", true));
        editor.apply();

        SharedPreferences data = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        work_widget = new Work_Widget();
        int[] mAppWidgetId = {data.getInt("data", 97)};
        work_widget.onUpdate(context, AppWidgetManager.getInstance(context), mAppWidgetId);

    }
}
