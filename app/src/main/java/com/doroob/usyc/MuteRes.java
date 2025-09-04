package com.doroob.usyc;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

public class MuteRes extends BroadcastReceiver {
    Work_Widget work_widget;

    // @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    @Override
    public void onReceive(Context context, Intent intent) {
        work_widget = new Work_Widget();
        // TODO: This method is called when the BroadcastReceiver is receiving
        // an Intent broadcast.
        SharedPreferences Mute = context.getSharedPreferences("mode_mute", Context.MODE_PRIVATE);
        SharedPreferences data = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = Mute.edit();
        if (Mute.getInt("mode_mute", 1) == 1) {
            editor.putInt("mode_mute", 0);
            Toast.makeText(context,context.getString(R.string.yes_in_mute)+"_"+context.getString(R.string.off)+"_", Toast.LENGTH_SHORT).show();
        } else {
            editor.putInt("mode_mute", 1);
            Toast.makeText(context,context.getString(R.string.yes_in_mute)+"_"+context.getString(R.string.on)+"_", Toast.LENGTH_SHORT).show();

        }
        editor.apply();
        int[] mAppWidgetId = {data.getInt("data", 97)};
        work_widget.onUpdate(context, AppWidgetManager.getInstance(context), mAppWidgetId);

        //throw new UnsupportedOperationException("Not yet implemented");
    }


}
