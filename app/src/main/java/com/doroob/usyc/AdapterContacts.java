package com.doroob.usyc;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

public class AdapterContacts extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements View.OnTouchListener {
    private static final String AUDIO_RECORDER_FOLDER = ".Recs";
    private static final String AUDIO_RECORDER_FILE_EXT_WAV = ".wav";
    private static final String AUDIO_RECORDER_TEMP_FILE = "record_temp.raw";
    private String ThePath, PPath;
    private MediaRecorder mediaRecorder;
    private final int RECORDER_BPP = 16;
    private int RECORDER_SAMPLER;
    private final int RECORDER_CHANNELS = AudioFormat.CHANNEL_IN_STEREO;
    private final int RECORDER_AUDIO_ENCODING = AudioFormat.ENCODING_PCM_16BIT;
    private MediaPlayer m;
    private NumbersDatabaseClass db;

    AudioRecord recorder;
    int bufferSize = 0;
    Thread recordingThread = null;
    boolean isRecording = false;
    List<VarContact> list = new ArrayList<>();
    Context context;
    InterstitialAd mInterstitialAd;
    Activity activity;

    public AdapterContacts(Context context, Activity activity) {
        this.activity = activity;
        this.context = context;
        db = new NumbersDatabaseClass(context);
    }

    public void setList(List<VarContact> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void addItem(VarContact varContact) {
        list.add(varContact);
        notifyItemInserted(list.size());
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        switch (viewType) {
            case 1:
                return new ContactsHolder(LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false));
            case 3:
            default:
                return new VHBannerAd(LayoutInflater.from(context).inflate(R.layout.item_contacts_list_banned_ad
                        , parent, false));
            case 2:
                return new ViewHolderNativeAds(
                        LayoutInflater.from(context).inflate(R.layout.native_ad_contacts, parent, false));

        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        final VarContact var = list.get(position);
        switch (var.getViewType()) {
            case 3:
                VHBannerAd holdBanner = (VHBannerAd) holder;
                AdRequest adRequest = new AdRequest.Builder().build();
                holdBanner.adViewBanner.loadAd(adRequest);
                break;
            case 1:
                final ContactsHolder hold = (ContactsHolder) holder;

                hold.tvName.setText(var.getContactName());
                hold.tvImage.setText(var.getContactName().toCharArray()[0] + "");
                switch (new Random().nextInt(10)) {
                    case 0:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c0));
                        break;
                    case 1:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c1));
                        break;
                    case 2:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c2));
                        break;
                    case 3:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c3));
                        break;
                    case 4:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c4));
                        break;
                    case 5:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c5));
                        break;
                    case 6:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c6));
                        break;
                    case 7:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c7));
                        break;
                    case 8:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c8));
                        break;
                    case 9:
                        hold.tvImage.setTextColor(ContextCompat.getColor(context, R.color.c9));
                        break;
                }

                hold.tvNumber.setText(var.getContactNumber());
                if (var.photoUri != null)
                    hold.civContactPhoto.setImageURI(var.photoUri);
                else
                    hold.civContactPhoto.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_add_contact_phone));

                bufferSize = AudioRecord.getMinBufferSize(8000,
                        AudioFormat.CHANNEL_CONFIGURATION_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);
/*
                hold.ivMic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!isRecording) {
                            ThePath = getFilename(var.contactNumber);
                            hold.ivMic.setImageResource(R.drawable.ic_baseline_stop_24);
                            isRecording = true;
                            Toast.makeText(context, R.string.recording, Toast.LENGTH_SHORT).show();
                            startRecording();
                        } else {
                            if (null != recorder) {
                                isRecording = false;
                                hold.ivMic.setImageResource(R.drawable.ic_mic);
                                hold.ivDelete.setVisibility(View.VISIBLE);
                                hold.ivPlay.setVisibility(View.VISIBLE);
                                int i = recorder.getState();
                                if (i == 1)
                                    recorder.stop();
                                recorder.release();
                                recorder = null;
                                recordingThread = null;
                            }
                            copyWaveFile(getTempFilename(), getFilename(var.contactNumber));
                            deleteTempFile();
                            var.setRegistered(true);
                            db.registerContact(var.getContactName(), "true");
                        }
                    }
                });
*/
                hold.ivMic.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                            ThePath = getFilename(var.contactNumber);
                            hold.ivMic.setImageResource(R.drawable.ic_mic_white);
                            hold.ivMic.setBackgroundResource(R.drawable.recording_bc);
                            isRecording = true;
                            startRecording();
                        } else if (motionEvent.getAction() == MotionEvent.ACTION_UP
                                || motionEvent.getAction() == MotionEvent.ACTION_CANCEL) {
                            if (null != recorder) {
                                isRecording = false;
                                hold.ivMic.setImageResource(R.drawable.ic_mic);
                                hold.ivMic.setBackgroundResource(R.drawable.img_bc);
                                hold.ivDelete.setVisibility(View.VISIBLE);
                                hold.ivPlay.setVisibility(View.VISIBLE);
                                int i = recorder.getState();
                                if (i == 1)
                                    recorder.stop();
                                recorder.release();
                                recorder = null;
                                recordingThread = null;
                            }
                            copyWaveFile(getTempFilename(), getFilename(var.contactNumber));
                            deleteTempFile();
                            var.setRegistered(true);
                            db.registerContact(var.getContactName(), "true");
                            showAd();
                        }
                        view.onTouchEvent(motionEvent);
                        return true;
                    }
                });

                if (var.isRegistered()) {
                    hold.ivDelete.setVisibility(View.VISIBLE);
                    hold.ivPlay.setVisibility(View.VISIBLE);
                } else {
                    hold.ivDelete.setVisibility(View.GONE);
                    hold.ivPlay.setVisibility(View.GONE);
                }

                hold.ivPlay.setOnClickListener(view -> on_Test(var.contactName, var.contactNumber));
                hold.ivDelete.setOnClickListener(view -> {
                    db.registerContact(var.getContactName(), "false");
                    hold.ivDelete.setVisibility(View.GONE);
                    hold.ivPlay.setVisibility(View.GONE);
                    var.setRegistered(false);
                    File out = new File(getFilename(var.getContactNumber()));
                    if (out.exists()) out.delete();
                });
                break;
            default:
            case 2:
                //ca-app-pub-7831733331383820/8632111404
                //test: ca-app-pub-3940256099942544/2247696110
                ViewHolderNativeAds holdNative = (ViewHolderNativeAds) holder;
                new ShowNativeAd().loadNativeAd(
                        context, holdNative.itemView, "ca-app-pub-7831733331383820/8632111404",
                        R.layout.native_ad_contacts);
                break;
        }
    }

    private void showAd() {
        if (mInterstitialAd != null) mInterstitialAd.show(activity);
    }

    public void on_Test(String name, String number) {
        PPath = getFilename(number);
        PlayIfnull();
        m = new MediaPlayer();
        try {
            m.setDataSource(PPath);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "ERROR IN SOURCE", Toast.LENGTH_SHORT).show();
        }
        try {
            m.prepare();
        } catch (IOException e) {
            Toast.makeText(context, "ERROR prepare", Toast.LENGTH_SHORT).show();
        } catch (IllegalStateException e) {
            Toast.makeText(context, "ERROR Illegal", Toast.LENGTH_SHORT).show();
        }

        m.start();

    }

    public void PlayIfnull() {
        if (m != null) {
            try {
                m.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteTempFile() {
        String File_Temp_Name = getTempFilename();
        File file = new File(File_Temp_Name);
        file.delete();
    }

    private void copyWaveFile(String inFilename, String outFilename) {
        SharedPreferences sampler = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        RECORDER_SAMPLER = sampler.getInt("SoundQuality", 32000);
        FileInputStream in = null;
        FileOutputStream out = null;
        long totalAudioLen = 0;
        long totalDataLen = totalAudioLen + 36;
        long longSampleRate = RECORDER_SAMPLER;
        int channels = 2;
        long byteRate = RECORDER_BPP * RECORDER_SAMPLER * channels / 8;
        byte[] data = new byte[bufferSize];

        try {
            in = new FileInputStream(inFilename);
            out = new FileOutputStream(outFilename);
            totalAudioLen = in.getChannel().size();
            totalDataLen = totalAudioLen + 36;

            //AppLogs.logString("File size: " + totalDataLen);
            WriteWaveFileHeader(out, totalAudioLen, totalDataLen,
                    longSampleRate, channels, byteRate);
            while (in.read(data) != -1) {
                out.write(data);
            }
            in.close();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void WriteWaveFileHeader(
            FileOutputStream out, long totalAudioLen,
            long totalDataLen, long longSampleRate, int channels,
            long byteRate) throws IOException {

        byte[] header = new byte[44];

        header[0] = 'R'; // RIFF/WAVE header
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = (byte) (totalDataLen & 0xff);
        header[5] = (byte) ((totalDataLen >> 8) & 0xff);
        header[6] = (byte) ((totalDataLen >> 16) & 0xff);
        header[7] = (byte) ((totalDataLen >> 24) & 0xff);
        header[8] = 'W';
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        header[12] = 'f'; // 'fmt ' chunk
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';
        header[16] = 16; // 4 bytes: size of 'fmt ' chunk
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        header[20] = 1; // format = 1
        header[21] = 0;
        header[22] = (byte) channels;
        header[23] = 0;
        header[24] = (byte) (longSampleRate & 0xff);
        header[25] = (byte) ((longSampleRate >> 8) & 0xff);
        header[26] = (byte) ((longSampleRate >> 16) & 0xff);
        header[27] = (byte) ((longSampleRate >> 24) & 0xff);
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        header[32] = (byte) (2 * 16 / 8); // block align
        header[33] = 0;
        header[34] = RECORDER_BPP; // bits per sample
        header[35] = 0;
        header[36] = 'd';
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = (byte) (totalAudioLen & 0xff);
        header[41] = (byte) ((totalAudioLen >> 8) & 0xff);
        header[42] = (byte) ((totalAudioLen >> 16) & 0xff);
        header[43] = (byte) ((totalAudioLen >> 24) & 0xff);

        out.write(header, 0, 44);
    }

    private void startRecording() {
        SharedPreferences sampler = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        RECORDER_SAMPLER = sampler.getInt("SoundQuality", 32000);
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            Toast.makeText(context, context.getString(R.string.givePermission), Toast.LENGTH_SHORT).show();
            return;
        }
        recorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                RECORDER_SAMPLER, RECORDER_CHANNELS, RECORDER_AUDIO_ENCODING, bufferSize);

        int i = recorder.getState();
        if (i == 1)
            recorder.startRecording();
        isRecording = true;
        recordingThread = new Thread(new Runnable() {
            @Override
            public void run() {
                writeAudioDataToFile();
            }
        }, "AudioRecorder Thread");
        recordingThread.start();
    }

    private void writeAudioDataToFile() {
        byte[] data = new byte[bufferSize];
        String filename = getTempFilename();
        FileOutputStream os = null;
        try {
            os = new FileOutputStream(filename);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        int read = 0;
        if (null != os) {
            while (isRecording) {
                read = recorder.read(data, 0, bufferSize);
                if (AudioRecord.ERROR_INVALID_OPERATION != read) {
                    try {
                        os.write(data);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            try {
                os.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String getFilename(String number) {
/*        char[] firName = Firname.toCharArray();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < firName.length; i++) {
            if (firName[i] == '"') firName[i] = '_';
            if ("?:|><".contains(String.valueOf(firName[i]))) firName[i] = '_';
        sb.append(firName[i]);
    }

    Firname =sb.toString();

    //dad2
    //Firname = dad
    String IfFound = db.correct(number);                  //dad    //dad2   //dad3
*/
        String filepath = context.getFilesDir().getPath();
        File file = new File(filepath, AUDIO_RECORDER_FOLDER);
        if (!file.exists()) {
            file.mkdirs();
        }

        return (file.getAbsolutePath() + "/" + db.correct(number) + AUDIO_RECORDER_FILE_EXT_WAV);
    }

    private String getTempFilename() {
        String filepath = context.getFilesDir().getPath();
        File file = new File(filepath, AUDIO_RECORDER_FOLDER);
        if (!file.exists()) {
            file.mkdirs();
        }
        File tempFile = new File(filepath, AUDIO_RECORDER_TEMP_FILE);
        if (tempFile.exists())
            tempFile.delete();
        return (file.getAbsolutePath() + "/" + AUDIO_RECORDER_TEMP_FILE);
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(position).getViewType();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {

        } else if (motionEvent.getAction() == MotionEvent.ACTION_UP) {

        }
        return false;
    }

    class ContactsHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvNumber, tvImage;
        ImageView ivMic, ivPlay, ivDelete;
        ImageView civContactPhoto;

        public ContactsHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvContactName);
            tvNumber = itemView.findViewById(R.id.tvContactNumber);
            tvImage = itemView.findViewById(R.id.tvImage);

            civContactPhoto = itemView.findViewById(R.id.civContactPhoto);
            ivMic = itemView.findViewById(R.id.ivMic);
            ivPlay = itemView.findViewById(R.id.ivplay);
            ivDelete = itemView.findViewById(R.id.ivDelete);

            AdRequest adRequest = new AdRequest.Builder().build();
            InterstitialAd.load(context, "ca-app-pub-7831733331383820/9942510374", adRequest
                    , new InterstitialAdLoadCallback() {
                        @Override
                        public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                            mInterstitialAd = interstitialAd;
                        }

                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            mInterstitialAd = null;
                        }
                    });

        }
    }

    class VHBannerAd extends ViewHolderNativeAds {
        AdView adViewBanner;

        public VHBannerAd(@NonNull View itemView) {
            super(itemView);
            adViewBanner = itemView.findViewById(R.id.bannerHome);
        }
    }

    class ViewHolderNativeAds extends RecyclerView.ViewHolder {

        public ViewHolderNativeAds(@NonNull View itemView) {
            super(itemView);
            //MobileAds.initialize(context, initializationStatus -> {

            //});
            //LoadNativeAd(itemView);
        }

        private void LoadNativeAd(final View root) {
            //ca-app-pub-7831733331383820/8632111404
            //test: ca-app-pub-3940256099942544/2247696110
            new ShowNativeAd().loadNativeAd(context, root, "ca-app-pub-3940256099942544/2247696110", R.layout.native_ad_contacts);
        }

    }
}
