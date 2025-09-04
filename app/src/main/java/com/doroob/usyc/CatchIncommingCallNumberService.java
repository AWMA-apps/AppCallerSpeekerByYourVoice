package com.doroob.usyc;

import static com.doroob.usyc.BroadK.TAG_FOLLOW_INCOMING_CALL;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.telecom.Call;
import android.telecom.CallScreeningService;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;


@RequiresApi(api = Build.VERSION_CODES.Q)
public class CatchIncommingCallNumberService extends CallScreeningService {


    @Override
    public void onScreenCall(@NonNull Call.Details details) {
        Log.d(TAG_FOLLOW_INCOMING_CALL, "onScreenCall");
        if (details.getCallDirection() == Call.Details.DIRECTION_INCOMING) {
            String number = details.getHandle().getSchemeSpecificPart();
            Log.d(TAG_FOLLOW_INCOMING_CALL, "Number: " + number);

            startService(new Intent(this,MyService.class)
                    .putExtra(TelephonyManager.EXTRA_INCOMING_NUMBER,number));


            Log.w(TAG_FOLLOW_INCOMING_CALL, "FINISH");
        }
    }
}