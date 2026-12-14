package com.yuval.tashchetz.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.yuval.tashchetz.R;
import com.yuval.tashchetz.ui.ViewModelFactory;
import com.yuval.tashchetz.ui.game.GameActivity;

/**
 * Home tab: continue the open puzzle, or start a new one by size.
 * The greeting shows the user's name from Firebase.
 * Sketch only: all the other numbers on the screen are placeholders in the layout.
 */
public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HomeViewModel viewModel =
                new ViewModelProvider(this, new ViewModelFactory()).get(HomeViewModel.class);
        TextView greeting = view.findViewById(R.id.text_greeting);
        // getViewLifecycleOwner and not "this": the Fragment's view can be destroyed while the Fragment lives on
        viewModel.getDisplayName().observe(getViewLifecycleOwner(), name -> {
            if (name == null || name.isEmpty()) {
                greeting.setText(R.string.home_greeting_no_name);
            } else {
                greeting.setText(getString(R.string.home_greeting, name));
            }
        });

        View.OnClickListener openGame = v -> startActivity(new Intent(requireContext(), GameActivity.class));
        view.findViewById(R.id.card_continue).setOnClickListener(openGame);
        view.findViewById(R.id.card_small).setOnClickListener(openGame);
        view.findViewById(R.id.card_large).setOnClickListener(openGame);
        view.findViewById(R.id.card_daily_teaser).setOnClickListener(openGame);
    }
}
