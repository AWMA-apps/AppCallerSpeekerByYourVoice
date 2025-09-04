package com.doroob.usyc;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.util.Log;

/**
 * Created by user on 02/04/2017.
 */
public class BroadK extends BroadcastReceiver {

    Context context;
    public static String TAG_FOLLOW_INCOMING_CALL = "FOLLOW_INCOMING_CALL";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.v(TAG_FOLLOW_INCOMING_CALL, "onReceive: " + intent.getAction() + " state: " + intent.getStringExtra(TelephonyManager.EXTRA_STATE));
        this.context = context;
        String PHONE_STATE = "android.intent.action.PHONE_STATE";
        if (intent.getAction().equals(PHONE_STATE) && Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            String pNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER),
                    newState = intent.getStringExtra(TelephonyManager.EXTRA_STATE);

            Log.d(TAG_FOLLOW_INCOMING_CALL, pNumber + newState);

            SharedPreferences settingsShPer = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
            SharedPreferences.Editor editorState = settingsShPer.edit();

            String oldState = settingsShPer.getString("state", "null");
            editorState.putString("state", newState);

            if (!newState.equals("RINGING") || pNumber != null) editorState.apply();
            if (!oldState.equals(newState))
                if (newState.equals("RINGING"))
                    context.startService(new Intent(context, MyService.class)
                            .putExtra(TelephonyManager.EXTRA_INCOMING_NUMBER, pNumber));
                else context.stopService(new Intent(context, MyService.class));
        }else if (!intent.getStringExtra(TelephonyManager.EXTRA_STATE).equals(TelephonyManager.EXTRA_STATE_RINGING)){
            Log.v(TAG_FOLLOW_INCOMING_CALL,"onReceive ELSE: state= "+intent.getStringExtra(TelephonyManager.EXTRA_STATE));
            context.stopService(new Intent(context, MyService.class));
        }
    }


}
