package com.doroob.usyc;

import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

/**
 * Created by user on 18/11/2018.
 */
public class AppServices {

    public static void showAboutAlert(final Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        final AlertDialog alertDialog = builder.create();
        View view = LayoutInflater.from(context).inflate(R.layout.alert_about_app, null);
        alertDialog.setView(view);
        alertDialog.setCancelable(true);
        String version = BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")";
        alertDialog.setButton(AlertDialog.BUTTON_NEGATIVE, context.getString(R.string.OK), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                alertDialog.dismiss();
            }
        });
        alertDialog.show();
        TextView ver = view.findViewById(R.id.tvVersion);
        ver.setText(version);
        ImageView ivGmail, ivFacebook, ivWhatsapp;
        ivGmail = view.findViewById(R.id.ivMyGmail);
        ivFacebook = view.findViewById(R.id.ivMyFacebook);
        ivWhatsapp = view.findViewById(R.id.ivMyWhatsapp);

        ivGmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                contactMeOnEmail(context,
                        "doroobstudio@gmail.com", context.getString(R.string.app_name)
                        , "Your Name: ", "Choose App");
            }
        });
        ivFacebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadUrl(context, "https://m.facebook.com/Mo.Alasadee");
            }
        });
        ivWhatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callNumber(context, "+967776046056");
            }
        });
    }

    public static void contactMeOnEmail(Context context, @Nullable String email, @Nullable String subject, @Nullable String text, @Nullable String chooserTitle) {
        if (email == null) email = "doroobstudio@gmail.com";
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", email, null));
        //i.setType("message/rfc822");
        i.putExtra(Intent.EXTRA_EMAIL, email);
        if (subject != null) i.putExtra(Intent.EXTRA_SUBJECT, subject);
        if (text != null) i.putExtra(Intent.EXTRA_TEXT, text);
        try {
            if (chooserTitle != null) context.startActivity(Intent.createChooser(i, chooserTitle));
            else context.startActivity(i);
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(context, "No Email App", Toast.LENGTH_SHORT).show();
        }
    }

    public static void loadUrl(Context context, String url) {
        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    public static void callNumber(Context context, String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number.trim()));
        context.startActivity(intent);
    }

    public static boolean setMuteMode(Context context) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorMUTe = settings.edit();
        boolean muteMode = settings.getBoolean("MuteMode", true);
        editorMUTe.putBoolean("MuteMode", !muteMode);
        editorMUTe.apply();

        Work_Widget work_widget = new Work_Widget();
        int[] mAppWidgetId = {settings.getInt("data", 97)};
        work_widget.onUpdate(context, AppWidgetManager.getInstance(context), mAppWidgetId);

        return settings.getBoolean("MuteMode", true);
    }

    public static boolean getMuteMode(Context context) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        return settings.getBoolean("MuteMode", true);
    }

    public static boolean getRepeatMode(Context context) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        return settings.getBoolean("Repeat", true);
    }

    public static boolean setRepeatMode(Context context) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorSettings = settings.edit();
        boolean repeatMode = settings.getBoolean("Repeat", true);
        editorSettings.putBoolean("Repeat", !repeatMode);
        editorSettings.apply();

        return settings.getBoolean("Repeat", true);
    }

    public static int repeatDelay(Context context, int value) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = settings.edit();
        if (value != -1)
            editor.putInt("RepeatDelay", value).apply();
        return settings.getInt("RepeatDelay", 5);
    }

    public static int soundValue(Context context, int value) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorMUTe = settings.edit();
        if (value != -1)
            editorMUTe.putInt("SoundValue", value).apply();

        return settings.getInt("SoundValue", 5);
    }

    public static int delayTime(Context context, int value) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorMUTe = settings.edit();
        if (value != -1)
            editorMUTe.putInt("DelayTime", value).apply();

        return settings.getInt("DelayTime", 10);
    }

    public static int SoundQuality(Context context, int value) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorMUTe = settings.edit();
        if (value != -1)
            editorMUTe.putInt("SoundQuality", value).apply();

        return settings.getInt("SoundQuality", 0);
    }

    static int selectedSoundQuality(Context context) {
        SharedPreferences settings = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        switch (settings.getInt("SoundQuality", 0)) {
            case 44000:
                return 0;
            case 32000:
                return 1;
            case 22000:
                return 2;
            case 16000:
                return 3;
            case 11000:
                return 4;
            case 8000:
                return 5;
            default:
                return 0;
        }
    }

    public static void rateApp(Context context, String backage) {
        Uri uri = Uri.parse("market://details?id=" + backage);
        Intent toMarket = new Intent(Intent.ACTION_VIEW, uri);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            toMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        } else
            toMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        try {
            context.startActivity(toMarket);
        } catch (ActivityNotFoundException e) {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + backage)));
        }
    }

    public static boolean getWorkMode(Context context, boolean switchMode) {
        SharedPreferences Work = context.getSharedPreferences("work", Context.MODE_PRIVATE);
        boolean working = Work.getBoolean("work", true);
        if (switchMode) Work.edit().putBoolean("work", !working).apply();
        return Work.getBoolean("work", true);
    }
}
