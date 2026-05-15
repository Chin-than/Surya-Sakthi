// FILE: ui/generationlog/GenerationLogFragment.java — MODIFIED for settings integration
package com.example.surya_shakti.ui.generationlog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.surya_shakti.R;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.databinding.FragmentGenerationLogBinding;
import com.example.surya_shakti.ui.settings.SettingsFragment;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class GenerationLogFragment extends Fragment {

    private FragmentGenerationLogBinding binding;
    private GenerationLogViewModel viewModel;
    private WeatherCondition selectedWeather = WeatherCondition.SUNNY;
    private boolean isSimulating = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentGenerationLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(GenerationLogViewModel.class);

        setupBatterySlider();
        setupWeatherToggle();
        setupSimulateSwitch();
        setupSaveButton();
        observeViewModel();

        // MODIFIED: Read per-unit rate from settings
        float savedRate = SettingsFragment.getPerUnitRate(requireContext());
        binding.etPerUnitRate.setText(String.format(Locale.getDefault(), "%.2f", savedRate));

        // MODIFIED: Auto-simulate if Simulate Mode is enabled in settings
        if (SettingsFragment.isSimulateModeEnabled(requireContext())) {
            binding.switchSimulate.setChecked(true);
            // isSimulating will be set true by the listener
        }
    }

    private void setupBatterySlider() {
        binding.sliderBattery.setValue(50f);
        binding.tvBatteryLabel.setText(String.format(Locale.getDefault(),
                getString(R.string.battery_format), 50));

        binding.sliderBattery.addOnChangeListener((slider, value, fromUser) ->
                binding.tvBatteryLabel.setText(String.format(Locale.getDefault(),
                        getString(R.string.battery_format), (int) value))
        );
    }

    private void setupWeatherToggle() {
        binding.toggleWeather.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnSunny) {
                selectedWeather = WeatherCondition.SUNNY;
            } else if (checkedId == R.id.btnPartlyCloudy) {
                selectedWeather = WeatherCondition.PARTLY_CLOUDY;
            } else if (checkedId == R.id.btnCloudy) {
                selectedWeather = WeatherCondition.CLOUDY;
            }
            // Re-simulate if toggle is on
            if (isSimulating) {
                viewModel.simulateGeneration(selectedWeather);
            }
        });
    }

    private void setupSimulateSwitch() {
        binding.switchSimulate.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isSimulating = isChecked;
            if (isChecked) {
                viewModel.simulateGeneration(selectedWeather);
                binding.etGenerated.setEnabled(false);
            } else {
                binding.etGenerated.setEnabled(true);
                binding.etGenerated.setText("");
            }
        });
    }

    private void setupSaveButton() {
        binding.btnSave.setOnClickListener(v -> {
            // MODIFIED: Dismiss keyboard on save
            dismissKeyboard();

            if (validateInputs()) {
                float generated = Float.parseFloat(binding.etGenerated.getText().toString().trim());
                float consumed = Float.parseFloat(binding.etConsumed.getText().toString().trim());
                int battery = (int) binding.sliderBattery.getValue();
                float perUnitRate = Float.parseFloat(binding.etPerUnitRate.getText().toString().trim());

                viewModel.saveLog(generated, consumed, battery, selectedWeather,
                        perUnitRate, isSimulating);
            }
        });
    }

    // MODIFIED: Dismiss keyboard utility
    private void dismissKeyboard() {
        View view = requireActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private boolean validateInputs() {
        boolean valid = true;

        // Validate Generated kWh
        String genText = binding.etGenerated.getText() != null ?
                binding.etGenerated.getText().toString().trim() : "";
        if (genText.isEmpty()) {
            binding.tilGenerated.setError(getString(R.string.error_required));
            valid = false;
        } else {
            try {
                float gen = Float.parseFloat(genText);
                if (gen <= 0) {
                    binding.tilGenerated.setError(getString(R.string.error_positive));
                    valid = false;
                } else {
                    binding.tilGenerated.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilGenerated.setError(getString(R.string.error_positive));
                valid = false;
            }
        }

        // Validate Consumed kWh
        String conText = binding.etConsumed.getText() != null ?
                binding.etConsumed.getText().toString().trim() : "";
        if (conText.isEmpty()) {
            binding.tilConsumed.setError(getString(R.string.error_required));
            valid = false;
        } else {
            try {
                float con = Float.parseFloat(conText);
                if (con <= 0) {
                    binding.tilConsumed.setError(getString(R.string.error_positive));
                    valid = false;
                } else {
                    binding.tilConsumed.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilConsumed.setError(getString(R.string.error_positive));
                valid = false;
            }
        }

        // Validate Battery (slider is always valid: 0–100)
        int battery = (int) binding.sliderBattery.getValue();
        if (battery < 0 || battery > 100) {
            valid = false;
        }

        // Validate Per Unit Rate
        String rateText = binding.etPerUnitRate.getText() != null ?
                binding.etPerUnitRate.getText().toString().trim() : "";
        if (rateText.isEmpty()) {
            binding.tilPerUnitRate.setError(getString(R.string.error_required));
            valid = false;
        } else {
            try {
                float rate = Float.parseFloat(rateText);
                if (rate <= 0) {
                    binding.tilPerUnitRate.setError(getString(R.string.error_positive));
                    valid = false;
                } else {
                    binding.tilPerUnitRate.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilPerUnitRate.setError(getString(R.string.error_positive));
                valid = false;
            }
        }

        return valid;
    }

    private void observeViewModel() {
        viewModel.getSimulatedGeneration().observe(getViewLifecycleOwner(), value -> {
            if (value != null && isSimulating) {
                binding.etGenerated.setText(String.format(Locale.getDefault(), "%.2f", value));
            }
        });

        viewModel.getSaveSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Snackbar.make(binding.getRoot(), getString(R.string.log_saved_success),
                                Snackbar.LENGTH_SHORT)
                        .setBackgroundTint(getResources().getColor(R.color.solar_green, null))
                        .setTextColor(getResources().getColor(R.color.solar_black, null))
                        .show();

                // Navigate back after short delay
                binding.getRoot().postDelayed(() -> {
                    if (isAdded()) {
                        Navigation.findNavController(binding.getRoot()).popBackStack();
                    }
                }, 1000);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
