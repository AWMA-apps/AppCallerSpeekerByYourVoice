package com.doroob.usyc;

import android.content.Context;

import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Build;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import android.os.PowerManager;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import android.widget.EditText;
import android.widget.LinearLayout;

import android.widget.SeekBar;
import android.widget.Spinner;

import android.widget.TextView;
import android.widget.Toast;

import com.doroob.usyc.app.cpp.SavedNumsDB;
import com.google.android.gms.ads.MobileAds;

import java.util.ArrayList;
import java.util.List;

public class AdapterSettings extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Context context;
    private List<VarList> mItems;
    SavedNumsDB db;
    private View parentView;

    public AdapterSettings(Context context) {
        this.context = context;
        db = new SavedNumsDB(context);
        mItems = new ArrayList();
    }

    public void setItems(List<VarList> data) {
        this.mItems.addAll(data);
        notifyDataSetChanged();
    }

    public void addItem(int position, VarList insertData) {
        mItems.add(position, insertData);
        notifyItemInserted(position);
    }

    public void addItem(VarList insertData) {
        mItems.add(insertData);
        notifyDataSetChanged();
    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        parentView = parent;
        LayoutInflater inflater = LayoutInflater.from(context);
        return new RecyclerViewHolder_Settings(inflater.inflate(R.layout.item_settings, parent, false));

    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int position) {
        final VarList varList = mItems.get(viewHolder.getAdapterPosition());
        if (viewHolder instanceof RecyclerViewHolder_Settings) {
            final RecyclerViewHolder_Settings holder = (RecyclerViewHolder_Settings) viewHolder;

            // check battery opt
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                if (pm.isIgnoringBatteryOptimizations(context.getPackageName())) {
                    holder.llBatOpt.setVisibility(View.GONE);
                } else {
                    holder.llBatOpt.setOnClickListener(v -> {
                        new android.app.AlertDialog.Builder(context)
                                .setTitle(R.string.outOfBatOpt)
                                .setMessage(R.string.batOptDet)
                                .setPositiveButton(R.string.OK, (dialogInterface, i) -> context.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))).show();
                    });
                }
            }else holder.llBatOpt.setVisibility(View.GONE);

            holder.sWorking.setOnClickListener(view -> {
                holder.sWorking.setChecked(AppServices.getWorkMode(context, true));
                if (!AppServices.getWorkMode(context, false)) {
                    holder.sWorking.setText(context.getString(R.string.enable));
                    holder.sWorking.setBackgroundColor(Color.RED);
                } else {
                    holder.sWorking.setText(context.getString(R.string.Disable));
                    holder.sWorking.setBackgroundColor(Color.WHITE);
                }
            });

            holder.sWorking.setChecked(AppServices.getWorkMode(context, false));
            if (!holder.sWorking.isChecked()) {
                holder.sWorking.setText(context.getString(R.string.enable));
                holder.sWorking.setBackgroundColor(Color.RED);
            }

            holder.sMuteMode.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    holder.sMuteMode.setChecked(AppServices.setMuteMode(context));
                    if (AppServices.getMuteMode(context)) {
                        holder.tvWarning.setText(R.string.it_will_work_ever_the_phone_in_mute_mode);
                    } else {
                        holder.tvWarning.setText(R.string.notIfSilent);
                    }
                }
            });
            if (varList.isMuteMode()) {
                holder.sMuteMode.setChecked(true);
                holder.tvWarning.setText(R.string.it_will_work_ever_the_phone_in_mute_mode);
            } else {
                holder.sMuteMode.setChecked(false);
                holder.tvWarning.setText(R.string.notIfSilent);
            }
            holder.sMuteMode.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    holder.sMuteMode.setChecked(AppServices.setMuteMode(context));
                    if (AppServices.getMuteMode(context)) {
                        holder.tvWarning.setText(R.string.it_will_work_ever_the_phone_in_mute_mode);
                    } else {
                        holder.tvWarning.setText(R.string.notIfSilent);
                    }
                }
            });

            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            holder.sbSoundValue.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            holder.sbSoundValue.setProgress(AppServices.soundValue(context, -1));
            holder.sbSoundValue.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                    AppServices.soundValue(context, i);
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });

            holder.tvDelayTime.setText(context.getString(R.string.time_to_delay) +
                    " " + AppServices.delayTime(context, -1) + " " + context.getString(R.string.second));
            holder.tvDelayTime.setOnClickListener(view -> showAlert(holder, false));

            setSampleSpinner(holder);
            holder.spSoundQuality.setSelection(AppServices.selectedSoundQuality(context));
            holder.sRepeat.setChecked(varList.isRepeatBoo());
            holder.sRepeat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    holder.sRepeat.setChecked(AppServices.setRepeatMode(context));
                    if (holder.sRepeat.isChecked()) {
                        holder.tvRepeatTime.setTextColor(Color.RED);
                    } else
                        holder.tvRepeatTime.setTextColor(Color.GRAY);
                }
            });

            holder.tvRepeatTime.setText(context.getString(R.string.repeatEch) + " " +
                    AppServices.repeatDelay(context, -1) + " " + context.getString(R.string.second));
            if (!varList.isRepeatBoo()) holder.tvRepeatTime.setTextColor(Color.GRAY);


            holder.tvRepeatTime.setOnClickListener(view -> showAlert(holder, true));

        }
    }

    private void showAlert(final RecyclerViewHolder_Settings holder, final boolean repeat) {
        View view = LayoutInflater.from(parentView.getContext()).inflate(R.layout.alert_delay_time, (ViewGroup) parentView, false);
        AlertDialog.Builder alertBuilder = new AlertDialog.Builder(context);
        alertBuilder.setView(view);

        final AlertDialog dialog = alertBuilder.create();
        dialog.setCancelable(true);
        dialog.show();

        final EditText editText = view.findViewById(R.id.etDelayTime);
        if (repeat)
            editText.setText(AppServices.repeatDelay(context, -1) + "");
        else
            editText.setText(AppServices.delayTime(context, -1) + "");
        TextView alertMSG = view.findViewById(R.id.tvAlertMsg);
        if (repeat) {
            alertMSG.setText(R.string.repeatingDelayTime);
        }
        TextView textView = view.findViewById(R.id.tvSubmit);
        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int delay = Integer.parseInt(editText.getText().toString());
                if (delay > 10 && delay < 25) {
                    if (repeat)
                        holder.tvRepeatTime.setText(context.getString(R.string.repeatEch) + " " +
                                AppServices.repeatDelay(context, delay) + " " + context.getString(R.string.second));
                    else
                        holder.tvDelayTime.setText(context.getString(R.string.time_to_delay) + " " +
                                AppServices.delayTime(context, delay) + " " + context.getString(R.string.second));
                    dialog.dismiss();
                } else {
                    Toast.makeText(context, R.string.mustBe3To12, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        return mItems.get(position).getViewType();
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }


    private class RecyclerViewHolder_Settings extends RecyclerView.ViewHolder {

        SwitchCompat sMuteMode, sRepeat, sWorking;
        TextView tvWarning, tvRepeatTime, tvDelayTime, tvBatteryOpt;
        LinearLayout llWarning, llBatOpt;
        SeekBar sbSoundValue;
        Spinner spSoundQuality;

        private RecyclerViewHolder_Settings(View itemView) {
            super(itemView);

            MobileAds.initialize(context, initializationStatus -> {

            });//ca-app-pub-7831733331383820/6257229500
            String testAd="ca-app-pub-3940256099942544/2247696110";
            new ShowNativeAd().loadNativeAd(context, itemView, "ca-app-pub-7831733331383820/6257229500"
                    , R.layout.native_ad_contacts);

            llBatOpt = itemView.findViewById(R.id.llBatOpt);
            sMuteMode = itemView.findViewById(R.id.sMuteMode);
            sRepeat = itemView.findViewById(R.id.sRepeatSpeaking);
            sWorking = itemView.findViewById(R.id.sWork);


            tvWarning = itemView.findViewById(R.id.tvWarning);
            tvRepeatTime = itemView.findViewById(R.id.tvRepeatDelayTime);
            tvDelayTime = itemView.findViewById(R.id.tvDelayTime);
            tvBatteryOpt = itemView.findViewById(R.id.tvBatteryOptimisation);

            llWarning = itemView.findViewById(R.id.llWarning);

            spSoundQuality = itemView.findViewById(R.id.spinnerSample);

            sbSoundValue = itemView.findViewById(R.id.sbSoundValue);

        }

    }

    public void setSampleSpinner(final RecyclerViewHolder_Settings holder) {
        final List<Integer> samples = new ArrayList<Integer>();
        samples.add(44000);
        samples.add(32000);
        samples.add(22000);
        samples.add(16000);
        samples.add(11000);
        samples.add(8000);

        ArrayAdapter adapter = new ArrayAdapter(context, android.R.layout.simple_spinner_item, samples);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spSoundQuality.setAdapter(adapter);
        holder.spSoundQuality.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                AppServices.SoundQuality(context, samples.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                holder.spSoundQuality.setSelection(AppServices.selectedSoundQuality(context));
            }
        });
    }

}
