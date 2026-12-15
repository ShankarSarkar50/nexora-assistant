package com.personalvoiceassistant;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final int REQUEST_SPEECH = 101;
    private static final int REQUEST_AUDIO = 102;
    private TextView status;
    private TextView history;
    private EditText commandInput;
    private TextToSpeech tts;
    private SharedPreferences prefs;
    private boolean ttsReady = false;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("assistant_data", MODE_PRIVATE);
        buildScreen();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int languageResult = tts.setLanguage(new Locale("bn", "BD"));
                if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                    languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(new Locale("bn"));
                }
                ttsReady = true;
            }
        });
        say("আমি প্রস্তুত। কী করতে হবে বলুন?");
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 34, 24, 24);
        root.setBackgroundColor(0xFF101827);

        TextView title = new TextView(this);
        title.setText("Personal Voice Assistant");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("বাংলায় কথা বলুন অথবা লিখুন");
        status.setTextColor(0xFFB8C7DC);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 22, 0, 22);
        root.addView(status);

        Button listen = makeButton("🎙 কথা বলুন");
        listen.setOnClickListener(v -> startListening());
        root.addView(listen);

        commandInput = new EditText(this);
        commandInput.setSingleLine(false);
        commandInput.setMinLines(2);
        commandInput.setHint("যেমন: YouTube খোলো");
        commandInput.setTextColor(0xFFFFFFFF);
        commandInput.setHintTextColor(0xFF9AA9BC);
        root.addView(commandInput);

        Button run = makeButton("কমান্ড চালাও");
        run.setOnClickListener(v -> runCommand(commandInput.getText().toString()));
        root.addView(run);

        TextView examples = new TextView(this);
        examples.setText("উদাহরণ: YouTube খোলো • WhatsApp খোলো • 017XXXXXXXX নম্বরে কল করো • আজ কত তারিখ • গুগলে আবহাওয়া খোঁজো • নোট লেখো বাজার করতে হবে");
        examples.setTextColor(0xFF9AA9BC);
        examples.setTextSize(13);
        examples.setPadding(0, 16, 0, 16);
        root.addView(examples);

        Button notes = makeButton("সংরক্ষিত নোট দেখুন");
        notes.setOnClickListener(v -> showNotes());
        root.addView(notes);

        ScrollView scroll = new ScrollView(this);
        history = new TextView(this);
        history.setTextColor(0xFFE5EAF2);
        history.setTextSize(14);
        history.setPadding(10, 18, 10, 10);
        scroll.addView(history);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        return b;
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_AUDIO);
            return;
        }
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "আপনার কথা বলুন");
            startActivityForResult(intent, REQUEST_SPEECH);
        } catch (ActivityNotFoundException e) {
            say("এই ফোনে ভয়েস রিকগনিশন সার্ভিস পাওয়া যাচ্ছে না।");
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                commandInput.setText(matches.get(0));
                runCommand(matches.get(0));
            }
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_AUDIO && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        } else if (requestCode == REQUEST_AUDIO) {
            say("মাইক্রোফোন অনুমতি ছাড়া কথা শুনতে পারব না।");
        }
    }

    private void runCommand(String raw) {
        if (raw == null || raw.trim().isEmpty()) return;
        String c = raw.trim();
        String lower = c.toLowerCase(Locale.ROOT);
        addHistory("আপনি: " + c);

        try {
            if (lower.contains("নোট লেখো") || lower.startsWith("note ")) {
                String note = c.replaceFirst("(?i)নোট লেখো|note", "").trim();
                prefs.edit().putString("notes", prefs.getString("notes", "") + (prefs.getString("notes", "").isEmpty() ? "" : "\n") + note).apply();
                say("নোট সংরক্ষণ করেছি।");
            } else if (lower.contains("নোট দেখ") || lower.contains("show notes")) {
                showNotes();
            } else if (lower.contains("নোট মুছ") || lower.contains("clear notes")) {
                prefs.edit().remove("notes").apply();
                say("সব নোট মুছে দিয়েছি।");
            } else if (lower.contains("কত তারিখ") || lower.contains("আজকের তারিখ") || lower.contains("date")) {
                say("আজ " + new SimpleDateFormat("dd MMMM yyyy", new Locale("bn", "BD")).format(new Date()));
            } else if (lower.contains("কয়টা বাজে") || lower.contains("সময়") || lower.contains("time")) {
                say("এখন " + new SimpleDateFormat("hh:mm a", new Locale("bn", "BD")).format(new Date()));
            } else if (lower.contains("কল কর") || lower.contains("ফোন কর") || lower.startsWith("call ")) {
                String number = c.replaceAll("[^0-9+]", "");
                if (number.length() >= 10) {
                    Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number));
                    startActivity(i);
                    say("কল করার স্ক্রিন খুলছি।");
                } else say("ফোন নম্বরটি বুঝতে পারিনি।");
            } else if (lower.contains("হোয়াটসঅ্যাপ") && (lower.contains("মেসেজ") || lower.contains("message"))) {
                openWhatsAppMessage(c);
            } else if (lower.contains("এসএমএস") || lower.contains("sms") || lower.contains("মেসেজ লিখ")) {
                openSmsComposer(c);
            } else if (lower.contains("ইমেইল") || lower.contains("email")) {
                Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
                i.putExtra(Intent.EXTRA_TEXT, c);
                startActivity(Intent.createChooser(i, "ইমেইল অ্যাপ বেছে নিন"));
            } else if (lower.contains("ম্যাপ") || lower.contains("গুগল ম্যাপ") || lower.contains("maps")) {
                openUrl("https://maps.google.com");
            } else if (lower.contains("ইউটিউব") || lower.contains("youtube")) {
                openApp("com.google.android.youtube", "https://youtube.com");
            } else if (lower.contains("হোয়াটসঅ্যাপ") || lower.contains("whatsapp")) {
                openApp("com.whatsapp", "https://whatsapp.com");
            } else if (lower.contains("ফেসবুক") || lower.contains("facebook")) {
                openApp("com.facebook.katana", "https://facebook.com");
            } else if (lower.contains("ইনস্টাগ্রাম") || lower.contains("instagram")) {
                openApp("com.instagram.android", "https://instagram.com");
            } else if (lower.contains("জিমেইল") || lower.contains("gmail")) {
                openApp("com.google.android.gm", "https://mail.google.com");
            } else if (lower.contains("ক্যালকুলেটর") || lower.contains("calculator")) {
                openApp("com.google.android.calculator", "https://www.google.com/search?q=calculator");
            } else if (lower.contains("গুগলে") || lower.contains("খুঁজ") || lower.startsWith("search ")) {
                String q = c.replaceAll("(?i)গুগলে|খুঁজে দেখ|খুঁজো|সার্চ কর|search", "").trim();
                openUrl("https://www.google.com/search?q=" + URLEncoder.encode(q.isEmpty() ? c : q, "UTF-8"));
            } else if (lower.contains("সাহায্য") || lower.contains("কি করতে পার")) {
                say("আমি ইউটিউব, হোয়াটসঅ্যাপ, ফেসবুক, ইনস্টাগ্রাম, জিমেইল, ম্যাপ খুলতে পারি; কল, এসএমএস, নোট, সময়, তারিখ এবং গুগল সার্চ করতে পারি।");
            } else {
                openUrl("https://www.google.com/search?q=" + URLEncoder.encode(c, "UTF-8"));
                say("কমান্ডটি সরাসরি বুঝতে পারিনি। গুগলে খুঁজছি।");
            }
        } catch (Exception e) {
            say("কাজটি করা যায়নি। আবার চেষ্টা করুন।");
        }
    }

    private void openWhatsAppMessage(String text) throws Exception {
        Matcher m = Pattern.compile("(\\+?\\d{10,15})").matcher(text);
        if (!m.find()) { say("WhatsApp নম্বরটি বলুন।"); return; }
        String number = m.group(1).replace("+", "");
        String message = text.replaceAll("(?i)হোয়াটসঅ্যাপ|whatsapp|মেসেজ পাঠাও|মেসেজ|message|পাঠাও", "")
                .replace(number, "").replaceAll("^\\s+|\\s+$", "");
        String url = "https://wa.me/" + number + "?text=" + URLEncoder.encode(message, "UTF-8");
        openUrl(url);
        say("WhatsApp-এ মেসেজ তৈরি করে খুলছি। পাঠানোর আগে দেখে নিন।");
    }

    private void openSmsComposer(String text) {
        Matcher m = Pattern.compile("(\\+?\\d{10,15})").matcher(text);
        if (!m.find()) { say("SMS নম্বরটি বলুন।"); return; }
        String number = m.group(1);
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + number));
        startActivity(i);
        say("SMS লেখার স্ক্রিন খুলছি।");
    }

    private void openApp(String packageName, String fallbackUrl) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch != null) {
            startActivity(launch);
        } else {
            openUrl(fallbackUrl);
        }
        say("অ্যাপটি খুলছি।");
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void showNotes() {
        String notes = prefs.getString("notes", "");
        String output = notes.isEmpty() ? "এখনো কোনো নোট নেই।" : "আপনার নোট:\n" + notes;
        status.setText(output);
        say(notes.isEmpty() ? "এখনো কোনো নোট নেই।" : "আপনার সংরক্ষিত নোট দেখাচ্ছি।");
    }

    private void say(String message) {
        status.setText(message);
        addHistory("সহকারী: " + message);
        if (ttsReady) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "assistant_reply");
    }

    private void addHistory(String line) {
        if (history != null) history.append(line + "\n\n");
    }

    @Override protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
