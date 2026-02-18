package edu.sjsu.android.nutrical.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.models.UserProfile;

@Database(entities = {Product.class, UserProfile.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ProductDao productDao();
    public abstract UserProfileDao userProfileDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Migration from version 1 to version 2: Add isFavorite column
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add isFavorite column with default value false
            database.execSQL("ALTER TABLE products ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0");
        }
    };

    // Migration from version 2 to version 3: Add age and gender to user_profile
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add age column with default value 0 (not set)
            database.execSQL("ALTER TABLE user_profile ADD COLUMN age INTEGER NOT NULL DEFAULT 0");
            // Add gender column with default empty string
            database.execSQL("ALTER TABLE user_profile ADD COLUMN gender TEXT NOT NULL DEFAULT ''");
        }
    };

    // Migration from version 3 to version 4: Fix nullable columns
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // SQLite doesn't support ALTER COLUMN, so we need to recreate the table
            // Create new table with correct schema
            database.execSQL("CREATE TABLE user_profile_new (" +
                    "id INTEGER PRIMARY KEY NOT NULL, " +
                    "weightKg REAL NOT NULL, " +
                    "weightLbs REAL NOT NULL, " +
                    "useMetric INTEGER NOT NULL, " +
                    "preferredExercises TEXT, " +
                    "age INTEGER NOT NULL DEFAULT 0, " +
                    "gender TEXT)");

            // Copy data from old table
            database.execSQL("INSERT INTO user_profile_new (id, weightKg, weightLbs, useMetric, preferredExercises, age, gender) " +
                    "SELECT id, weightKg, weightLbs, useMetric, preferredExercises, age, gender FROM user_profile");

            // Drop old table
            database.execSQL("DROP TABLE user_profile");

            // Rename new table to original name
            database.execSQL("ALTER TABLE user_profile_new RENAME TO user_profile");
        }
    };

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "nutrical_database")
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                            .fallbackToDestructiveMigration() // Recreate DB if migration fails
                            .addCallback(roomCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback roomCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            // Initialize default user profile
            databaseWriteExecutor.execute(() -> {
                UserProfileDao userProfileDao = INSTANCE.userProfileDao();
                UserProfile defaultProfile = new UserProfile();
                defaultProfile.setWeightKg(70.0); // Default 70kg
                defaultProfile.setUseMetric(true);
                userProfileDao.insert(defaultProfile);
            });
        }
    };
}
