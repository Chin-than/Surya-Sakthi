// FILE: ui/savingsreport/SavingsReportFragment.java
package com.example.surya_shakti.ui.savingsreport;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.surya_shakti.R;
import com.example.surya_shakti.databinding.FragmentSavingsReportBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class SavingsReportFragment extends Fragment {

    private FragmentSavingsReportBinding binding;
    private SavingsReportViewModel viewModel;
    private EnergyLogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSavingsReportBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SavingsReportViewModel.class);

        setupRecyclerView();
        setupFab();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new EnergyLogAdapter();
        binding.rvEnergyLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvEnergyLogs.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabExport.setOnClickListener(v -> {
            viewModel.exportToCsv().observe(getViewLifecycleOwner(), uri -> {
                if (uri != null) {
                    shareCsv(uri);
                } else {
                    Snackbar.make(binding.getRoot(),
                                    getString(R.string.export_failed), Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(getResources().getColor(R.color.solar_red, null))
                            .show();
                }
            });
        });
    }

    private void shareCsv(Uri uri) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/csv");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Surya-Shakti Energy Report");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_report)));
    }

    private void observeViewModel() {
        // Summary banner
        viewModel.getTotalSavings().observe(getViewLifecycleOwner(), savings ->
                binding.tvTotalSavings.setText(String.format(Locale.getDefault(),
                        getString(R.string.thirty_day_savings_format), savings))
        );

        viewModel.getTotalGenerated().observe(getViewLifecycleOwner(), gen -> {
            Float con = viewModel.getTotalConsumed().getValue();
            if (con == null) con = 0f;
            binding.tvTotals.setText(String.format(Locale.getDefault(),
                    getString(R.string.totals_format), gen, con));
        });

        viewModel.getTotalConsumed().observe(getViewLifecycleOwner(), con -> {
            Float gen = viewModel.getTotalGenerated().getValue();
            if (gen == null) gen = 0f;
            binding.tvTotals.setText(String.format(Locale.getDefault(),
                    getString(R.string.totals_format), gen, con));
        });

        viewModel.getAverageIndependence().observe(getViewLifecycleOwner(), avg ->
                binding.tvAvgIndependence.setText(String.format(Locale.getDefault(),
                        getString(R.string.avg_independence_format), avg))
        );

        // Bar chart + RecyclerView
        viewModel.getLast30DaysLogs().observe(getViewLifecycleOwner(), logs -> {
            if (logs == null || logs.isEmpty()) {
                binding.emptyStateContainer.setVisibility(View.VISIBLE);
                binding.rvEnergyLogs.setVisibility(View.GONE);
            } else {
                binding.emptyStateContainer.setVisibility(View.GONE);
                binding.rvEnergyLogs.setVisibility(View.VISIBLE);
                adapter.submitList(logs);
            }
            binding.barChartView.setData(logs);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
