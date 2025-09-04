package com.doroob.usyc;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.ActivityResultRegistry;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.doroob.usyc.app.cpp.SavedNumsDB;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_PERMISSION_CODE = 9;
    private RecyclerView recyclerView;
    private Activity activity;
    private Context context;
    private TextView tvMainActivityTitle;
    private AdapterContacts adapterContacts;
    private List<VarContact> list = new ArrayList<>();
    private NumbersDatabaseClass numbersDatabaseClass;
    private LinearLayout llHint;
    private EditText etSearch;
    private FirebaseAnalytics mFirebaseAnalytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        FirebaseApp.initializeApp(/*context=*/ this);

        context = this;
        activity = this;
        llHint = findViewById(R.id.llHint);
        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                filterResults(charSequence);
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        recyclerView = findViewById(R.id.rvContacts);
        tvMainActivityTitle = findViewById(R.id.tvMainActivityTitle);
        adapterContacts = new AdapterContacts(context, MainActivity.this);
        numbersDatabaseClass = new NumbersDatabaseClass(MainActivity.this);

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);

        //GOOGLE ADS
        MobileAds.initialize(this, initializationStatus -> {
        });

        //ca-app-pub-7831733331383820/9078015728
        AdView adView = findViewById(R.id.bannerHome);
        AdRequest request = new AdRequest.Builder().build();
        adView.loadAd(request);

        recyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        recyclerView.setAdapter(adapterContacts);

        if (notPermissions()) getPermissions();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestScreenRole();
        }
        if (numbersDatabaseClass.size() <= 0) {
            tvMainActivityTitle.setOnClickListener(null);
            tvMainActivityTitle.setText(R.string.loading);
            waited = false;
            waitMe();
        } else {
            getContactsFromDatabase();
        }

        //refreshAd(findViewById(R.id.nativeAdView));
        checkAppValidity();
    }

    /*
        @RequiresApi(Build.VERSION_CODES.Q)
        private fun requestScreeningRole() {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as RoleManager
            val isHeld = roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            if (!isHeld) {
                //ask the user to set your app as the default screening app
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                resultLauncher.launch(intent)
            } else {
                //you are already the default screening app!
            }
        }

        var resultLauncher =
                registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                Toast.makeText(this,"GRANTED!",Toast.LENGTH_SHORT).show()
            }else
                Toast.makeText(this,"NOT GRANTED!",Toast.LENGTH_SHORT).show()
        }
        */
    @RequiresApi(Build.VERSION_CODES.Q)
    private boolean requestScreenRole() {
        RoleManager ro = (RoleManager) getSystemService(ROLE_SERVICE);
        boolean isHeld = ro.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);
        if (!isHeld) {
            Intent intent = ro.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING);
            launcher.launch(intent);
            return false;
        } else return true;
    }

    ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() != RESULT_OK) {
                        Toast.makeText(activity, "Failed!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private void checkAppValidity() {
        FirebaseDatabase fd = FirebaseDatabase.getInstance();
        DatabaseReference dr = fd.getReference();
        dr.child("MANAGE").child("UPDATE").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    int ver = snapshot.child("ver").getValue(Integer.class);
                    if (ver > BuildConfig.VERSION_CODE) {
                        String title = snapshot.child("title").getValue().toString();
                        String msg = snapshot.child("msg").getValue().toString();
                        boolean cancelAble = snapshot.child("cancelable").getValue(Boolean.class);
                        boolean exit = snapshot.child("exit").getValue(Boolean.class);
                        String url = snapshot.child("url").getValue().toString();
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(title)
                                .setMessage(msg)
                                .setCancelable(cancelAble)
                                .setPositiveButton(title, (dialogInterface, i) -> {
                                    OpenUri(Uri.parse(url));
                                    if (exit) finishAffinity();
                                }).show();
                    }
                } catch (Exception e) {
                    //Toast.makeText(activity, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(activity, error.toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshAd(final View root) {
        new ShowNativeAd().loadNativeAd(context, root, "ca-app-pub-7831733331383820/8632111404", R.layout.native_ad_contacts_bottom);
    }

    private void OpenUri(Uri uri) {
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }

    private void filterResults(CharSequence charSequence) {
        if (charSequence.length() <= 0 || charSequence.toString().isEmpty())
            adapterContacts.setList(list);
        List<VarContact> filteredList = new ArrayList<>();

        for (VarContact o : list) {
            try {
                if (o.contactName.toLowerCase().contains(charSequence.toString().toLowerCase()) || o.contactNumber.contains(charSequence)) {
                    filteredList.add(o);
                }
            } catch (Exception ignored) {

            }
        }
        adapterContacts.setList(filteredList);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_activity_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_contact:
                OpenUri(Uri.parse("https://www.beladsoft.com/2022/06/caller-speaker-by-your-voice-pro-apk.html"));
                break;
            case R.id.menu_info:
                llHint.setVisibility(View.VISIBLE);
                break;
            case R.id.menu_refresh:
                tvMainActivityTitle.setText(R.string.loading);
                waited = false;
                waitMe();
                break;
            case R.id.menu_setting:
                startActivity(new Intent(MainActivity.this, Settings.class));
                break;
            case R.id.menu_privacyPolicy:
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://doroobstudio.blogspot.com/2021/01/caller-speaker-by-your-voice-android-app.html")));
                break;
        }
        return super.onOptionsItemSelected(item);

    }

    public void inSendNotes(View view) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=+967776046056")));
    }

    boolean waited = false;

    public void waitMe() {
        final int speed = 300;
        final Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (!waited) {
                    waited = true;
                    handler.postDelayed(this, speed);
                } else {
                    getContacts();
                    tvMainActivityTitle.setVisibility(View.GONE);
                    getContactsFromDatabase();
                }
            }
        };
        handler.postDelayed(runnable, speed);
    }

    private void getContactsFromDatabase() {
        list.clear();
        tvMainActivityTitle.setText(R.string.loading);
        for (VarContact varContact : numbersDatabaseClass.varContacts()) {
            varContact.setViewType(1);
            list.add(varContact);
        }
        final Collator arabicCollator = Collator.getInstance(new Locale("ar"));
        Collections.sort(list, (varContact, t1) -> arabicCollator.compare(varContact.getContactName(), t1.getContactName()));
        tvMainActivityTitle.setVisibility(View.GONE);
        if (ShowNativeAd.isNetworkAvailable(MainActivity.this)) {
            list.add(1, new VarContact(2));
        }
        adapterContacts.setList(list);
    }

    private boolean notPermissions() {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                ;
    }


    private void getPermissions() {
        tvMainActivityTitle.setText(R.string.givePermission);
        ActivityCompat.requestPermissions(activity,
                new String[]{
                        Manifest.permission.READ_CONTACTS, Manifest.permission.READ_PHONE_STATE
                        , Manifest.permission.RECORD_AUDIO
                }, REQUEST_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && grantResults[1] == PackageManager.PERMISSION_GRANTED
                && grantResults[2] == PackageManager.PERMISSION_GRANTED
            //&& grantResults[3] == PackageManager.PERMISSION_GRANTED
        ) {
            tvMainActivityTitle.setOnClickListener(null);
            tvMainActivityTitle.setText(R.string.loading);
            waited = false;
            waitMe();
        } else {
            tvMainActivityTitle.setText(R.string.givePermission);
            tvMainActivityTitle.setOnClickListener(view -> {
            });

        }
    }

    private static final String[] PROJECTION = new String[]{
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.Contacts.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.Contacts.PHOTO_URI
    };

    private void getContacts() {
        ContentResolver cr = getContentResolver();
        Cursor cursor = cr.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, PROJECTION, null, null, null);
        if (cursor != null) {
            try {
                final int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                final int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                final int photo = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Contactables.PHOTO_URI);
                final long _ID = cursor.getColumnIndex(ContactsContract.Contacts._ID);

                String name, number, photo_uri;
                while (cursor.moveToNext()) {
                    name = cursor.getString(nameIndex);
                    number = cursor.getString(numberIndex).trim();
                    photo_uri = cursor.getString(photo);
                    // VarContact var = new VarContact(name, number, String.valueOf(_ID), Uri.parse(photo_uri));
                    numbersDatabaseClass.updateContacts(name, number,
                            String.valueOf(_ID)
                            , photo_uri != null ? photo_uri : "");
                }
            } finally {
                cursor.close();

                List<VarContact> varContactList = new SavedNumsDB(context).varContactList();
                for (VarContact varContact : varContactList) {
                    try {
                        numbersDatabaseClass.updateContacts(varContact.contactName, varContact.contactNumber);
                    } catch (Exception ignored) {

                    }
                }
            }
        }
    }

    public void onRemoveLLHint(View view) {
        llHint.setVisibility(View.GONE);
    }
}