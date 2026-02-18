package edu.sjsu.android.nutrical.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import edu.sjsu.android.nutrical.database.AppDatabase;
import edu.sjsu.android.nutrical.database.UserProfileDao;
import edu.sjsu.android.nutrical.models.UserProfile;

public class UserProfileRepository {
    private UserProfileDao userProfileDao;
    private LiveData<UserProfile> userProfile;

    public UserProfileRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        userProfileDao = database.userProfileDao();
        userProfile = userProfileDao.getUserProfile();
    }

    public LiveData<UserProfile> getUserProfile() {
        return userProfile;
    }

    public void insert(UserProfile profile) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userProfileDao.insert(profile);
        });
    }

    public void update(UserProfile profile) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userProfileDao.update(profile);
        });
    }
}
