package com.example.mvvm_note.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mvvm_note.R;
import com.example.mvvm_note.data.model.AirPollution;
import com.example.mvvm_note.data.model.Weather;
import com.example.mvvm_note.databinding.FragmentAvisBinding;
import com.example.mvvm_note.viewmodel.AvisSeance;
import com.example.mvvm_note.viewmodel.MeteoViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AvisFragment extends Fragment {

    private FragmentAvisBinding binding;
    private MeteoViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAvisBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Même ViewModel que l'accueil : il charge la météo ET l'air
        viewModel = new ViewModelProvider(this).get(MeteoViewModel.class);

        viewModel.getAir().observe(getViewLifecycleOwner(), this::afficherAir);
        viewModel.getMeteo().observe(getViewLifecycleOwner(), this::afficherMeteo);
    }

    // Critère 1 : qualité de l'air (libellé français + PM2,5)
    private void afficherAir(AirPollution air) {
        int aqi = AvisSeance.extraireAqi(air);
        if (aqi < 0) {
            return;
        }
        binding.textAvisAir.setText(AvisSeance.libelleIndiceAir(aqi));

        binding.textAvisPm25.setText(getString(
                R.string.format_pm25,
                air.getMesure().getComposants().getPm25()));
        binding.textAvisPm25.setVisibility(View.VISIBLE);

        recomputerAvis(aqi, AvisSeance.extraireTemperature(
                viewModel.getMeteo().getValue()));
    }

    // Critère 2 : conditions météo
    private void afficherMeteo(Weather meteo) {
        if (meteo == null || meteo.getMain() == null) {
            return;
        }
        binding.textAvisTemperature.setText(getString(
                R.string.format_temperature,
                meteo.getMain().getTemperature()));
        binding.textAvisTemperature.setVisibility(View.VISIBLE);

        binding.textAvisMeteo.setText(getString(
                R.string.format_details,
                meteo.getDescription(),
                meteo.getMain().getHumidite()));

        recomputerAvis(AvisSeance.extraireAqi(viewModel.getAir().getValue()),
                meteo.getMain().getTemperature());
    }

    // Chaque décision n'est affichée que lorsque les deux critères sont là
    private void recomputerAvis(int aqi, double temperature) {
        if (aqi < 0 || temperature <= -999) {
            return; // attendre la deuxième donnée
        }

        String avisTerre = AvisSeance.avisTerre(aqi, temperature);
        binding.textAvisTerre.setText(avisTerre);
        binding.textAvisTerre.setTextColor(
                AvisSeance.MAINTENUE.equals(avisTerre) ? 0xFF2E7D32 : 0xFFB00020);

        String avisEau = AvisSeance.avisEau(aqi, temperature);
        binding.textAvisEau.setText(avisEau);
        binding.textAvisEau.setTextColor(
                AvisSeance.MAINTENUE.equals(avisEau) ? 0xFF2E7D32 : 0xFFB00020);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
