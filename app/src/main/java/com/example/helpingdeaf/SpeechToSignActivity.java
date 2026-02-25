package com.example.helpingdeaf;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpeechToSignActivity extends AppCompatActivity {

    private static final int AUDIO_PERMISSION_CODE = 201;

    private SpeechRecognizer speechRecognizer;
    private Intent speechIntent;

    private TextView tvRecognizedText;
    private ImageView imgSign;
    private Button btnRecord;
    private LinearLayout statusChip;
    private TextView tvStatusChip;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isRecording = false;
    private List<View> waveformBars;

    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speech_to_sign);

        tvRecognizedText = findViewById(R.id.tvRecognizedText);
        imgSign = findViewById(R.id.imgSign);
        btnRecord = findViewById(R.id.btnRecord);
        statusChip = findViewById(R.id.statusChip);
        tvStatusChip = findViewById(R.id.tvStatusChip);

        waveformBars = new ArrayList<>();
        waveformBars.add(findViewById(R.id.sbar1));
        waveformBars.add(findViewById(R.id.sbar2));
        waveformBars.add(findViewById(R.id.sbar3));
        waveformBars.add(findViewById(R.id.sbar4));
        waveformBars.add(findViewById(R.id.sbar5));
        waveformBars.add(findViewById(R.id.sbar6));
        waveformBars.add(findViewById(R.id.sbar7));
        waveformBars.add(findViewById(R.id.sbar8));
        waveformBars.add(findViewById(R.id.sbar9));
        waveformBars.add(findViewById(R.id.sbar10));
        waveformBars.add(findViewById(R.id.sbar11));
        waveformBars.add(findViewById(R.id.sbar12));

        mode = getIntent().getStringExtra("MODE");
        if (mode == null) {
            Toast.makeText(this, "Mode missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnRecord.setOnClickListener(v -> {
            if (!isRecording) startRecording();
            else stopRecording();
        });

        checkAudioPermission();
    }

    private void checkAudioPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    AUDIO_PERMISSION_CODE
            );
        } else {
            setupSpeechRecognizer();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == AUDIO_PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            setupSpeechRecognizer();
        }
    }

    private void setupSpeechRecognizer() {

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);

        speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");

        speechRecognizer.setRecognitionListener(new RecognitionListener() {

            @Override
            public void onResults(Bundle results) {

                ArrayList<String> matches =
                        results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);

                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).toLowerCase();
                    tvRecognizedText.setText(spokenText);

                    updateStatus("PROCESSING...");
                    showSignImage(spokenText);
                }
            }

            @Override
            public void onReadyForSpeech(Bundle params) {
                updateStatus("LISTENING...");
            }

            @Override public void onEndOfSpeech() {}
            @Override public void onError(int error) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void startRecording() {
        isRecording = true;
        speechRecognizer.startListening(speechIntent);
        btnRecord.setText("Stop Recording");
        updateStatus("LISTENING...");
        startWaveformAnimation();
    }

    private void stopRecording() {
        completeProcessingState();
    }

    private void completeProcessingState() {

        isRecording = false;

        if (speechRecognizer != null) {
            try {
                speechRecognizer.stopListening();
            } catch (Exception ignored) {}
        }

        handler.removeCallbacksAndMessages(null);

        for (View bar : waveformBars) {
            if (bar != null) {
                bar.animate().scaleY(1f).setDuration(200).start();
            }
        }

        btnRecord.setText("Start Recording");

        updateStatus("PROCESSED");
    }

    private void updateStatus(String text) {
        if (tvStatusChip != null) {
            tvStatusChip.setText(text);
        }
    }

    private void showSignImage(String sentence) {

        String[] words = sentence.split("\\s+");

        for (String word : words) {
            String imagePath = "signs/" + mode + "/" + word + ".png";

            try {
                InputStream is = getAssets().open(imagePath);
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                imgSign.setImageBitmap(bitmap);

                completeProcessingState();   // 🔥 Stop waveform + reset button
                return;

            } catch (Exception ignored) {}
        }

        imgSign.setImageResource(R.drawable.no_sign);
        updateStatus("NO SIGN FOUND");
        completeProcessingState();
    }

    private void startWaveformAnimation() {

        Random random = new Random();

        for (View bar : waveformBars) {

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!isRecording) return;

                    float scale = 0.4f + random.nextFloat();
                    bar.animate()
                            .scaleY(scale)
                            .setDuration(200)
                            .withEndAction(() -> handler.postDelayed(this, 180))
                            .start();
                }
            }, 50);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (speechRecognizer != null) speechRecognizer.destroy();
    }
}
