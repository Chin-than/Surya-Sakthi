// FILE: ui/savingsreport/EnergyLogAdapter.java
package com.example.surya_shakti.ui.savingsreport;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.surya_shakti.R;
import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.databinding.ItemEnergyLogBinding;
import com.example.surya_shakti.util.DateUtils;
import com.example.surya_shakti.util.EnergyCalculator;

import java.util.Locale;

public class EnergyLogAdapter extends ListAdapter<EnergyLog, EnergyLogAdapter.LogViewHolder> {

    public EnergyLogAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<EnergyLog> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<EnergyLog>() {
                @Override
                public boolean areItemsTheSame(@NonNull EnergyLog oldItem, @NonNull EnergyLog newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull EnergyLog oldItem, @NonNull EnergyLog newItem) {
                    return oldItem.getDate() == newItem.getDate()
                            && oldItem.getGeneratedKwh() == newItem.getGeneratedKwh()
                            && oldItem.getConsumedKwh() == newItem.getConsumedKwh();
                }
            };

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEnergyLogBinding binding = ItemEnergyLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        private final ItemEnergyLogBinding binding;

        LogViewHolder(ItemEnergyLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EnergyLog log) {
            // Date
            binding.tvLogDate.setText(DateUtils.formatDisplayDate(log.getDate()));

            // Weather emoji
            String emoji = "☀";
            if (log.getWeatherCondition() == WeatherCondition.PARTLY_CLOUDY) emoji = "🌤";
            else if (log.getWeatherCondition() == WeatherCondition.CLOUDY) emoji = "☁";
            binding.tvWeatherEmoji.setText(emoji);

            // Generated | Consumed
            binding.tvGenCon.setText(String.format(Locale.getDefault(),
                    "%.1f kWh | %.1f kWh", log.getGeneratedKwh(), log.getConsumedKwh()));

            // Net
            float net = EnergyCalculator.calculateNetEnergy(log.getGeneratedKwh(), log.getConsumedKwh());
            boolean isExport = net >= 0;
            String netText = isExport
                    ? String.format(Locale.getDefault(), "+%.1f kWh (Export)", net)
                    : String.format(Locale.getDefault(), "%.1f kWh (Deficit)", net);
            binding.tvNet.setText(netText);
            binding.tvNet.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(),
                    isExport ? R.color.solar_green : R.color.solar_red));

            // Savings
            float savings = EnergyCalculator.calculateSavings(
                    log.getGeneratedKwh(), log.getConsumedKwh(), log.getPerUnitRateRupees());
            binding.tvSavingsAmount.setText(String.format(Locale.getDefault(), "₹%.2f", savings));

            // Independence progress bar
            float independence = EnergyCalculator.calculateGreenIndependenceScore(
                    log.getGeneratedKwh(), log.getConsumedKwh());
            binding.progressIndependence.setProgress((int) independence);

            // MODIFIED: Grid Export chip
            if (EnergyCalculator.isOverGeneration(log.getGeneratedKwh(), log.getConsumedKwh())) {
                binding.chipGridExport.setVisibility(View.VISIBLE);
            } else {
                binding.chipGridExport.setVisibility(View.GONE);
            }
        }
    }
}
