package com.salah.awkat;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * RecyclerView adapter for prayer time cards.
 */
public class PrayerAdapter extends RecyclerView.Adapter<PrayerAdapter.ViewHolder> {

    private final Context context;
    private final Date[] times;
    private final SharedPreferences prefs;

    private static final int[] PRAYER_ICONS = {
        R.drawable.ic_fajr,
        R.drawable.ic_dhuhr,
        R.drawable.ic_asr,
        R.drawable.ic_maghrib,
        R.drawable.ic_isha
    };

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName, tvTime;

        ViewHolder(View v) {
            super(v);
            ivIcon = v.findViewById(R.id.ivPrayerIcon);
            tvName = v.findViewById(R.id.tvPrayerName);
            tvTime = v.findViewById(R.id.tvPrayerTime);
        }
    }

    public PrayerAdapter(Context context, Date[] times, SharedPreferences prefs) {
        this.context = context;
        this.times   = times;
        this.prefs   = prefs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_prayer, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvName.setText(PrayerCalculator.PRAYER_NAMES[position]);
        holder.ivIcon.setImageResource(PRAYER_ICONS[position]);

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", new Locale("ar"));
        holder.tvTime.setText(sdf.format(times[position]));

        // Highlight the next upcoming prayer
        long now = System.currentTimeMillis();
        boolean isPast = times[position].getTime() < now;
        boolean isNext = false;
        if (!isPast) {
            isNext = true;
            for (int j = 0; j < position; j++) {
                if (times[j].getTime() > now) { isNext = false; break; }
            }
        }

        if (isNext) {
            holder.itemView.setAlpha(1.0f);
            holder.itemView.setBackgroundResource(R.drawable.bg_card_active);
        } else if (isPast) {
            holder.itemView.setAlpha(0.5f);
            holder.itemView.setBackgroundResource(R.drawable.bg_card_normal);
        } else {
            holder.itemView.setAlpha(0.85f);
            holder.itemView.setBackgroundResource(R.drawable.bg_card_normal);
        }
    }

    @Override
    public int getItemCount() { return times != null ? times.length : 0; }
}
