package com.example.helpingdeaf;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import org.tensorflow.lite.support.audio.TensorAudio;
import org.tensorflow.lite.support.label.Category;
import org.tensorflow.lite.task.audio.classifier.AudioClassifier;
import org.tensorflow.lite.task.audio.classifier.Classifications;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AmbulanceDetectorActivity extends AppCompatActivity {

    private static final int AUDIO_PERMISSION_CODE = 101;
    private static final int NOTIFICATION_PERMISSION_CODE = 102;
    private static final float SIREN_THRESHOLD = 0.35f;
    private static final int DETECTION_COOLDOWN_MS = 5000;

    private AudioClassifier classifier;
    private AudioRecord audioRecord;
    private TensorAudio tensorAudio;
    private ExecutorService executorService;
    private boolean isListening = false;
    private long lastAlertTime = 0;

    private MediaRecorder mediaRecorder;
    private boolean isMeasuring = false;

    private Button btnStop;
    private TextView tvStatus, tvSessionDuration, tvAmbientLevel;

    private Handler handler = new Handler(Looper.getMainLooper());
    private int sessionSeconds = 0;
    private List<View> waveformBars = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ambulance_detector);

        tvStatus = findViewById(R.id.tvStatus);
        tvSessionDuration = findViewById(R.id.tvSessionDuration);
        tvAmbientLevel = findViewById(R.id.tvAmbientLevel);
        btnStop = findViewById(R.id.btnStop);

        waveformBars.add(findViewById(R.id.bar1));
        waveformBars.add(findViewById(R.id.bar2));
        waveformBars.add(findViewById(R.id.bar3));
        waveformBars.add(findViewById(R.id.bar4));
        waveformBars.add(findViewById(R.id.bar5));
        waveformBars.add(findViewById(R.id.bar6));
        waveformBars.add(findViewById(R.id.bar7));
        waveformBars.add(findViewById(R.id.bar8));
        waveformBars.add(findViewById(R.id.bar9));
        waveformBars.add(findViewById(R.id.bar10));
        waveformBars.add(findViewById(R.id.bar11));
        waveformBars.add(findViewById(R.id.bar12));

        startPulseAnimation();
        startWaveformAnimation();
        blinkLiveDot();
        startSessionTimer();

        btnStop.setOnClickListener(v -> {
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(200).start())
                    .start();
            tvStatus.setText("Detection stopped");
            btnStop.setEnabled(false);
            stopListening();
            stopAmbientLevelMeter();
            navigateToHome();
        });

        executorService = Executors.newSingleThreadExecutor();
        requestPermissionsIfNeeded();
    }

    /* ---------------- PERMISSIONS ---------------- */

    private void requestPermissionsIfNeeded() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    AUDIO_PERMISSION_CODE);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_CODE);
            return;
        }

        startListening();
        //startAmbientLevelMeter();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestPermissionsIfNeeded();
        } else {
            finish();
        }
    }

    /* ---------------- REAL-TIME AUDIO ---------------- */

    private void startListening() {
        try {
            classifier = AudioClassifier.createFromFile(this, "yamnet.tflite");
            audioRecord = classifier.createAudioRecord();
            tensorAudio = classifier.createInputTensorAudio();
            audioRecord.startRecording();
            isListening = true;

            if (executorService == null || executorService.isShutdown()) {
                executorService = Executors.newSingleThreadExecutor();
            }

            executorService.execute(() -> {
                while (isListening) {
                    tensorAudio.load(audioRecord);
                    List<Classifications> results = classifier.classify(tensorAudio);
                    processResults(results);
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void processResults(List<Classifications> results) {
        long now = System.currentTimeMillis();
        if (now - lastAlertTime < DETECTION_COOLDOWN_MS) return;

        for (Classifications cls : results) {
            for (Category cat : cls.getCategories()) {
                String label = cat.getLabel().toLowerCase();
                if ((label.contains("siren") || label.contains("ambulance")
                        || label.contains("emergency") || label.contains("alarm"))
                        && cat.getScore() > SIREN_THRESHOLD) {
                    lastAlertTime = now;
                    runOnUiThread(this::triggerAlert);
                    return;
                }
            }
        }
    }

    private void stopListening() {
        isListening = false;
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }
        if (audioRecord != null) {
            try {
                audioRecord.stop();
            } catch (Exception ignored) {}
            audioRecord.release();
            audioRecord = null;
        }
    }

    /* ---------------- AMBIENT SOUND LEVEL ---------------- */

    private void startAmbientLevelMeter() {
        if (tvAmbientLevel == null) return;

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile("/dev/null");

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isMeasuring = true;
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Runnable meterRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isMeasuring || mediaRecorder == null) return;

                double amplitude = mediaRecorder.getMaxAmplitude();
                if (amplitude > 0) {
                    double db = 20 * Math.log10(amplitude / 32768.0);
                    if (db < 0) db = 0;
                    tvAmbientLevel.setText(String.format(Locale.getDefault(), "%.0f dB", db));
                }

                handler.postDelayed(this, 500);
            }
        };
        handler.post(meterRunnable);
    }

    private void stopAmbientLevelMeter() {
        isMeasuring = false;
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
            } catch (Exception ignored) {}
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }

    /* ---------------- ALERT ---------------- */

    private void triggerAlert() {
        vibratePhone();
        showNotification();
    }

    private void vibratePhone() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(5000, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(5000);
        }
    }

    private void showNotification() {
        String channelId = "ambulance_alert_channel";
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Ambulance Detector", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("🚑 Ambulance Detected")
                .setContentText("Emergency siren detected nearby")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        manager.notify(1, notification);
    }

    /* ---------------- NAVIGATION ---------------- */

    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    /* ---------------- ANIMATIONS ---------------- */

    private void startPulseAnimation() {
        View ring1 = findViewById(R.id.pulseRing1);
        View ring2 = findViewById(R.id.pulseRing2);

        ObjectAnimator scaleX1 = ObjectAnimator.ofFloat(ring1, "scaleX", 0.85f, 1.3f);
        scaleX1.setDuration(1400);
        scaleX1.setRepeatCount(ObjectAnimator.INFINITE);

        ObjectAnimator scaleY1 = ObjectAnimator.ofFloat(ring1, "scaleY", 0.85f, 1.3f);
        scaleY1.setDuration(1400);
        scaleY1.setRepeatCount(ObjectAnimator.INFINITE);

        ObjectAnimator alpha1 = ObjectAnimator.ofFloat(ring1, "alpha", 0.5f, 0f);
        alpha1.setDuration(1400);
        alpha1.setRepeatCount(ObjectAnimator.INFINITE);

        AnimatorSet pulse1 = new AnimatorSet();
        pulse1.playTogether(scaleX1, scaleY1, alpha1);

        ObjectAnimator scaleX2 = ObjectAnimator.ofFloat(ring2, "scaleX", 0.9f, 1.2f);
        scaleX2.setDuration(1400);
        scaleX2.setRepeatCount(ObjectAnimator.INFINITE);
        scaleX2.setStartDelay(300);

        ObjectAnimator scaleY2 = ObjectAnimator.ofFloat(ring2, "scaleY", 0.9f, 1.2f);
        scaleY2.setDuration(1400);
        scaleY2.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY2.setStartDelay(300);

        ObjectAnimator alpha2 = ObjectAnimator.ofFloat(ring2, "alpha", 0.6f, 0f);
        alpha2.setDuration(1400);
        alpha2.setRepeatCount(ObjectAnimator.INFINITE);
        alpha2.setStartDelay(300);

        AnimatorSet pulse2 = new AnimatorSet();
        pulse2.playTogether(scaleX2, scaleY2, alpha2);

        pulse1.start();
        pulse2.start();
    }

    private void startWaveformAnimation() {
        float densities = getResources().getDisplayMetrics().density;
        for (int i = 0; i < waveformBars.size(); i++) {
            View bar = waveformBars.get(i);
            long delay = i * 60L;
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    int minH = (int) (10 * densities);
                    int maxH = (int) (48 * densities);
                    float targetH = (float) (new Random().nextInt(maxH - minH) + minH);
                    bar.animate()
                            .scaleY(targetH / Math.max(bar.getHeight(), 1))
                            .setDuration(250)
                            .withEndAction(() -> handler.postDelayed(this, 200))
                            .start();
                }
            }, delay);
        }
    }

    private void blinkLiveDot() {
        View dot = findViewById(R.id.liveDot);
        Runnable blink = new Runnable() {
            @Override
            public void run() {
                dot.animate().alpha(0f).setDuration(500).withEndAction(() ->
                        dot.animate().alpha(1f).setDuration(500).withEndAction(() ->
                                handler.postDelayed(this, 200)
                        ).start()
                ).start();
            }
        };
        handler.post(blink);
    }

    private void startSessionTimer() {
        sessionSeconds = 0;
        Runnable timerRunnable = new Runnable() {
            @Override
            public void run() {
                int mins = sessionSeconds / 60;
                int secs = sessionSeconds % 60;
                tvSessionDuration.setText(String.format("%d:%02d", mins, secs));
                sessionSeconds++;
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timerRunnable);
    }

    /* ---------------- LIFECYCLE ---------------- */

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopListening();
        stopAmbientLevelMeter();
        handler.removeCallbacksAndMessages(null);
    }
}
