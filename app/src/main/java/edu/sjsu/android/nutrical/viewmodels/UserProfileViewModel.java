package edu.sjsu.android.nutrical.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import edu.sjsu.android.nutrical.models.UserProfile;
import edu.sjsu.android.nutrical.repository.UserProfileRepository;

public class UserProfileViewModel extends AndroidViewModel {
    private UserProfileRepository repository;
    private LiveData<UserProfile> userProfile;

    public UserProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new UserProfileRepository(application);
        userProfile = repository.getUserProfile();
    }

    public LiveData<UserProfile> getUserProfile() {
        return userProfile;
    }

    public void insert(UserProfile profile) {
        repository.insert(profile);
    }

    public void update(UserProfile profile) {
        repository.update(profile);
    }
}
