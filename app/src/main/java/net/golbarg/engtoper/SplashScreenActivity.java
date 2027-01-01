package net.golbarg.engtoper;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.animation.DecelerateInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import net.golbarg.engtoper.databinding.ActivitySplashBinding;
import net.golbarg.engtoper.db.OfflineDatabaseHandler;
import net.golbarg.engtoper.ui.intro.IntroActivity;
import net.golbarg.engtoper.util.AppPreferences;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SplashScreenActivity extends AppCompatActivity {

    // Long enough for the entrance animation to finish before we leave the screen
    private static final long MIN_SPLASH_DURATION_MS = 1300;

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ExecutorService executor;
    private boolean isNavigated = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppPreferences.getThemeMode(this));
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutBottomStatus, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setTranslationY(-bars.bottom);
            return windowInsets;
        });

        // The splash should not be dismissable mid-load
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
            }
        });

        playEntranceAnimation();

        long startTime = System.currentTimeMillis();

        // Pre-initialize database in background
        executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                OfflineDatabaseHandler dbHandler = new OfflineDatabaseHandler(getApplicationContext());
                dbHandler.openDatabase();
            } catch (Exception e) {
                e.printStackTrace();
            }

            long elapsed = System.currentTimeMillis() - startTime;
            long remaining = Math.max(0, MIN_SPLASH_DURATION_MS - elapsed);

            handler.postDelayed(this::navigateNext, remaining);
        });
    }

    /** The two language tiles slide in from their own sides and meet, then the name follows. */
    private void playEntranceAnimation() {
        binding.splashGradient.animate().alpha(1f).setDuration(400).start();
        slideIn(binding.tileEnglish, -56, 0, 0);
        slideIn(binding.tilePersian, 56, 0, 0);
        slideIn(binding.txtAppName, 0, 16, 200);
        slideIn(binding.txtTagline, 0, 16, 280);
        slideIn(binding.layoutBottomStatus, 0, 0, 500);
    }

    /** Fades {@code view} in while it moves to its place from the given offset (in dp). */
    private void slideIn(View view, int fromX, int fromY, long delay) {
        float density = getResources().getDisplayMetrics().density;
        view.setTranslationX(fromX * density);
        if (fromY != 0) view.setTranslationY(fromY * density);
        ViewPropertyAnimator animator = view.animate()
                .alpha(1f).translationX(0f)
                .setStartDelay(delay)
                .setDuration(450)
                .setInterpolator(new DecelerateInterpolator(2f));
        if (fromY != 0) animator.translationY(0f);
    }

    private void navigateNext() {
        if (isNavigated || isFinishing() || isDestroyed()) return;
        isNavigated = true;

        Class<?> target = AppPreferences.isIntroCompleted(this) ? MainActivity.class : IntroActivity.class;
        Intent next = new Intent(this, target);
        if (getIntent().getExtras() != null) next.putExtras(getIntent().getExtras());
        startActivity(next);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (executor != null) executor.shutdown();
        super.onDestroy();
    }
}
