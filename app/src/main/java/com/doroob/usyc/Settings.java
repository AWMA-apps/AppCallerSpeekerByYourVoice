package com.doroob.usyc;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.doroob.usyc.app.cpp.SavedNumsDB;

public class Settings extends AppCompatActivity {

    RecyclerView rvRecyclerView;
    LinearLayoutManager layoutManager;
    AdapterSettings adapter;
    SavedNumsDB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        rvRecyclerView = findViewById(R.id.rvRecyclerView);
        layoutManager = new LinearLayoutManager(Settings.this, LinearLayoutManager.VERTICAL, false);
        rvRecyclerView.setLayoutManager(layoutManager);

        db = new SavedNumsDB(this);
        adapter = new AdapterSettings(Settings.this);
        rvRecyclerView.setAdapter(adapter);

        fillAdapter();
    }

    private void fillAdapter() {
        VarList varList = new VarList();
        varList.setMuteMode(AppServices.getMuteMode(this));
        varList.setRepeatBoo(AppServices.getRepeatMode(this));
        varList.setViewType(3);
        adapter.addItem(0, varList);

    }

    public void onInfo(View vi) {
        //AppServices.showAboutAlert(Settings.this);
        String version = BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")";
        String msg = getString(R.string.about_app) +"\n\n"+
                getString(R.string.version) + "\n" +
                version + "\n\n" +
                getString(R.string.studio) + "\n" +
                getString(R.string.doroob_studio) + "\n\n" +
                getString(R.string.developer) + "\n" +
                "Muhammad S. Al-Asadie";

        new AlertDialog.Builder(this)
                .setTitle(R.string.About)
                .setMessage(msg)
                .setNegativeButton(R.string.OK, null)
                .show();

    }

    public void inSendNotes(View view) {
        String email = "doroobstudio@gmail.com";
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", email, null));
        i.putExtra(Intent.EXTRA_EMAIL, email);
        i.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        try {
            startActivity(Intent.createChooser(i, "eMail"));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "ليس لديكم تطبيق يستخدم البريد الإلكتروني", Toast.LENGTH_SHORT).show();
        }
    }

    public void onShare(View view) {
        String text = getString(R.string.app_name) + "\n" + getString(R.string.about_app) + "\n" +
                "https://play.google.com/store/apps/details?id=" + getPackageName();
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        intent.setType("text/plain");
        startActivity(Intent.createChooser(intent, "Share"));
    }

    public void onRate(View view) {
        AppServices.rateApp(Settings.this, getPackageName());
    }
}
