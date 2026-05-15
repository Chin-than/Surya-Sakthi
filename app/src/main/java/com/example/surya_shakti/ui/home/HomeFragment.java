// FILE: ui/home/HomeFragment.java — MODIFIED for empty state + over-generation badge
package com.example.surya_shakti.ui.home;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.surya_shakti.R;
import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.databinding.FragmentHomeBinding;
import com.example.surya_shakti.util.EnergyCalculator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private ObjectAnimator pulseAnimator;
    private ObjectAnimator exportBadgeAnimator; // MODIFIED: for blinking export badge

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        setupDateDisplay();
        setupWeatherChip();
        setupFab();
        setupEmptyState(); // MODIFIED: empty state button
        observeViewModel();
    }

    private void setupDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        binding.tvDate.setText(sdf.format(new Date()));
    }

    private void setupWeatherChip() {
        binding.chipWeather.setOnClickListener(v -> viewModel.cycleWeather());

        viewModel.getCurrentWeather().observe(getViewLifecycleOwner(), weather -> {
            if (weather == null) return;
            switch (weather) {
                case SUNNY:
                    binding.chipWeather.setText(getString(R.string.weather_sunny));
                    break;
                case PARTLY_CLOUDY:
                    binding.chipWeather.setText(getString(R.string.weather_partly_cloudy));
                    break;
                case CLOUDY:
                    binding.chipWeather.setText(getString(R.string.weather_cloudy));
                    break;
            }
        });
    }

    private void setupFab() {
        binding.fabLogEnergy.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_home_to_generationLog)
        );
    }

    // MODIFIED: Setup empty state button
    private void setupEmptyState() {
        binding.btnLogToday.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_home_to_generationLog)
        );
    }

    private void observeViewModel() {
        // Observe today's log
        viewModel.getTodayLog().observe(getViewLifecycleOwner(), this::updateDashboard);

        // Observe savings
        viewModel.getTodaySavings().observe(getViewLifecycleOwner(), savings ->
                binding.tvSavings.setText(String.format(Locale.getDefault(),
                        getString(R.string.savings_format), savings))
        );

        // MODIFIED: Observe over-generation & export with animated badge
        viewModel.getIsOverGeneration().observe(getViewLifecycleOwner(), isOver -> {
            if (isOver != null && isOver) {
                binding.tvExport.setVisibility(View.VISIBLE);
                binding.tvExportBadge.setVisibility(View.VISIBLE);
                startExportBadgeAnimation();
            } else {
                binding.tvExport.setVisibility(View.GONE);
                binding.tvExportBadge.setVisibility(View.GONE);
                stopExportBadgeAnimation();
            }
        });

        viewModel.getExportKwh().observe(getViewLifecycleOwner(), exportKwh -> {
            if (exportKwh != null && exportKwh > 0) {
                // MODIFIED: Show green export text
                binding.tvExport.setText(String.format(Locale.getDefault(),
                        getString(R.string.export_net_format), exportKwh));
                binding.tvExport.setTextColor(ContextCompat.getColor(requireContext(), R.color.solar_green));
            }
        });

        // Observe peak sun
        viewModel.getIsPeakSun().observe(getViewLifecycleOwner(), isPeak -> {
            if (isPeak != null && isPeak) {
                binding.cardPeakSun.setVisibility(View.VISIBLE);
                startPulseAnimation();
            } else {
                binding.cardPeakSun.setVisibility(View.GONE);
                stopPulseAnimation();
            }
        });

        // Observe independence score
        viewModel.getIndependenceScore().observe(getViewLifecycleOwner(), score -> {
            // Score is used in circular view via updateDashboard
        });
    }

    // MODIFIED: Updated to handle empty state
    private void updateDashboard(EnergyLog log) {
        if (log != null) {
            // Show data views, hide empty state
            binding.dataContainer.setVisibility(View.VISIBLE);
            binding.emptyStateContainer.setVisibility(View.GONE);

            float gen = log.getGeneratedKwh();
            float con = log.getConsumedKwh();
            float net = EnergyCalculator.calculateNetEnergy(gen, con);
            float independence = EnergyCalculator.calculateGreenIndependenceScore(gen, con);

            binding.tvGenerated.setText(String.format(Locale.getDefault(),
                    getString(R.string.kwh_format), gen));
            binding.tvConsumed.setText(String.format(Locale.getDefault(),
                    getString(R.string.kwh_format), con));

            // MODIFIED: Net — green with export arrow if positive
            if (net >= 0 && EnergyCalculator.isOverGeneration(gen, con)) {
                binding.tvNet.setText(String.format(Locale.getDefault(), "▲ +%.1f kWh", net));
                binding.tvNet.setTextColor(ContextCompat.getColor(requireContext(), R.color.solar_green));
            } else {
                String netPrefix = net >= 0 ? "+" : "";
                binding.tvNet.setText(String.format(Locale.getDefault(), "%s%.1f kWh", netPrefix, net));
                binding.tvNet.setTextColor(ContextCompat.getColor(requireContext(),
                        net >= 0 ? R.color.solar_green : R.color.solar_red));
            }

            // Circular view
            float maxKwh = 10f;
            float conPercent = Math.min(100f, (con / maxKwh) * 100f);
            float genPercent = Math.min(100f, (gen / maxKwh) * 100f);
            binding.circularEnergyView.setData(conPercent, genPercent, independence);
        } else {
            // MODIFIED: Show empty state, hide data views
            binding.dataContainer.setVisibility(View.GONE);
            binding.emptyStateContainer.setVisibility(View.VISIBLE);
        }
    }

    private void startPulseAnimation() {
        if (pulseAnimator != null && pulseAnimator.isRunning()) return;

        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
                binding.cardPeakSun,
                PropertyValuesHolder.ofFloat("alpha", 1f, 0.6f, 1f)
        );
        pulseAnimator.setDuration(1500);
        pulseAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        pulseAnimator.start();
    }

    private void stopPulseAnimation() {
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
    }

    // MODIFIED: Animated blinking yellow export badge
    private void startExportBadgeAnimation() {
        if (exportBadgeAnimator != null && exportBadgeAnimator.isRunning()) return;

        exportBadgeAnimator = ObjectAnimator.ofPropertyValuesHolder(
                binding.tvExportBadge,
                PropertyValuesHolder.ofFloat("alpha", 1f, 0.3f, 1f)
        );
        exportBadgeAnimator.setDuration(1000);
        exportBadgeAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        exportBadgeAnimator.start();
    }

    private void stopExportBadgeAnimation() {
        if (exportBadgeAnimator != null) {
            exportBadgeAnimator.cancel();
            exportBadgeAnimator = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPulseAnimation();
        stopExportBadgeAnimation();
        binding = null;
    }
}
