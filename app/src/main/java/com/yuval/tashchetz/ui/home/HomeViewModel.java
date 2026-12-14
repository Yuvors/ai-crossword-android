package com.yuval.tashchetz.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.yuval.tashchetz.data.AuthRepository;

/**
 * State of the home tab. For now only the user's name for the greeting;
 * later also the open puzzle and how many puzzles are ready in each size.
 */
public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> displayName = new MutableLiveData<>();

    public HomeViewModel(AuthRepository authRepository) {
        displayName.setValue(authRepository.getDisplayName());
    }

    /** The name the user chose when registering. May be null or empty. */
    public LiveData<String> getDisplayName() {
        return displayName;
    }
}
