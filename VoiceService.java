package com.voice.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.Toast;
import java.util.ArrayList;

public class VoiceService extends AccessibilityService implements RecognitionListener {
    private SpeechRecognizer sr;
    private Button mic;

    @Override
    protected void onServiceConnected() {
        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(this);
        mic = new Button(this);
        mic.setText("🎤");
        mic.setOnClickListener(v -> sr.startListening(
            new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")));
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        getSystemService(WindowManager.class).addView(mic, p);
    }

    @Override
    public void onResults(Bundle r) {
        ArrayList<String> list = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list == null || list.isEmpty()) return;
        String cmd = list.get(0);
        Toast.makeText(this, cmd, Toast.LENGTH_SHORT).show();
        if (cmd.contains("পেছনে") || cmd.contains("পিছনে")) performGlobalAction(GLOBAL_ACTION_BACK);
        else if (cmd.contains("হোম")) performGlobalAction(GLOBAL_ACTION_HOME);
        else if (cmd.contains("নোটিফিকেশন")) performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
    }

    @Override public void onError(int e) {
        Toast.makeText(this, "সমস্যা: " + e, Toast.LENGTH_SHORT).show();
    }
    @Override public void onDestroy() {
        if (sr != null) sr.destroy();
        super.onDestroy();
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public void onReadyForSpeech(Bundle b) {}
    @Override public void onBeginningOfSpeech() {}
    @Override public void onRmsChanged(float v) {}
    @Override public void onBufferReceived(byte[] b) {}
    @Override public void onEndOfSpeech() {}
    @Override public void onPartialResults(Bundle b) {}
    @Override public void onEvent(int t, Bundle b) {}
}
