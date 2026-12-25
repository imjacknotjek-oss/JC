package com.jackmiller.com;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private int ivory = Color.rgb(255, 248, 240);
    private int dark = Color.rgb(26, 15, 10);
    private int orange = Color.rgb(194, 65, 12);
    private int mocha = Color.rgb(74, 44, 26);
    private static final int REQ_IMAGE = 710;
    private static final int REQ_FILE = 711;
    private static final int REQ_CAMERA = 712;
    private static final int REQ_VOICE = 713;
    private static final int REQ_MIC_PERMISSION = 714;
    private LocalStore store;
    private LinearLayout root;
    private LinearLayout content;
    private EditText activeInput;
    private String theme = "Colossal Premium";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new LocalStore(this);
        theme = store.getTheme();
        applyPalette();
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);
        buildShell();
        showPage("Chat");
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ivory);
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(20, 15, 20, 15);
        header.setBackgroundColor(dark);
        TextView mark = text("JC", 17, ivory, true);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable markBg = new GradientDrawable();
        markBg.setColor(orange);
        markBg.setCornerRadius(18);
        mark.setBackground(markBg);
        header.addView(mark, new LinearLayout.LayoutParams(42, 42));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(12, 0, 0, 0);
        titles.addView(text("JC Assistant", 18, ivory, true));
        titles.addView(text("COLOSSAL PREMIUM EDITION", 9, Color.rgb(214, 180, 153), true));
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(text("1.0.0", 11, Color.rgb(220, 190, 165), false));
        root.addView(header);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(7, 8, 7, 8);
        nav.setBackgroundColor(Color.WHITE);
        String[] pages = {"Chat", "Riwayat", "Proyek", "Pengaturan"};
        String[] labels = "English".equals(store.getLanguage())
            ? new String[]{"Chat", "History", "Projects", "Settings"}
            : new String[]{"Chat", "Riwayat", "Proyek", "Pengaturan"};
        for (int i = 0; i < pages.length; i++) {
            final String item = pages[i];
            TextView tab = text(labels[i], 11, mocha, true);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(3, 13, 3, 13);
            nav.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
            tab.setOnClickListener(v -> showPage(item));
        }
        root.addView(nav);
        setContentView(root);
    }

    private void showPage(String selected) {
        content.removeAllViews();
        if ("Chat".equals(selected)) showChat();
        else if ("Riwayat".equals(selected)) showHistory();
        else if ("Proyek".equals(selected)) showProjects();
        else showSettings();
    }

    private void showChat() {
        LinearLayout area = new LinearLayout(this);
        area.setOrientation(LinearLayout.VERTICAL);
        area.setPadding(16, 15, 16, 10);
        content.addView(area, new LinearLayout.LayoutParams(-1, -1));
        area.addView(text("Percakapan baru", 21, dark, true));
        TextView sub = text("Tempat ide dan pekerjaanmu dimulai.", 12, mocha, false);
        sub.setPadding(0, 4, 0, 12);
        area.addView(sub);
        ScrollView scroll = new ScrollView(this);
        LinearLayout messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(0, 4, 0, 8);
        scroll.addView(messages);
        area.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        List<JSONObject> history = store.getMessages();
        if (history.isEmpty()) {
            addBubble(messages, "Halo! Aku JC Assistant. Aku siap membantu menyusun ide, menulis, dan mencari solusi. Integrasi AI akan diaktifkan setelah penyedia AI dikonfigurasi.", false);
        } else {
            for (JSONObject item : history) addBubble(messages, item.optString("text"), item.optBoolean("user"));
        }

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(8, 8, 8, 8);
        GradientDrawable composerBg = new GradientDrawable();
        composerBg.setColor(Color.WHITE);
        composerBg.setCornerRadius(24);
        composer.setBackground(composerBg);

        TextView attach = tool("＋");
        composer.addView(attach, new LinearLayout.LayoutParams(38, 42));
        attach.setOnClickListener(v -> showAttachmentOptions());

        TextView mic = tool("🎙");
        composer.addView(mic, new LinearLayout.LayoutParams(38, 42));
        mic.setOnClickListener(v -> startVoiceInput());

        activeInput = new EditText(this);
        activeInput.setSingleLine(true);
        activeInput.setTextSize(14);
        activeInput.setHint("Tulis pesan...");
        activeInput.setPadding(10, 7, 10, 7);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(ivory);
        inputBg.setCornerRadius(20);
        activeInput.setBackground(inputBg);
        composer.addView(activeInput, new LinearLayout.LayoutParams(0, -2, 1));

        TextView send = tool("↑");
        send.setTextColor(Color.WHITE);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setColor(orange);
        sendBg.setCornerRadius(22);
        send.setBackground(sendBg);
        composer.addView(send, new LinearLayout.LayoutParams(42, 42));
        send.setOnClickListener(v -> {
            String message = activeInput.getText().toString().trim();
            if (message.isEmpty()) return;
            store.addMessage(message, true);
            store.addMessage("Integrasi AI belum aktif. Pesanmu tersimpan di perangkat. Pilih penyedia AI dan konfigurasi API secara aman untuk mengaktifkan jawaban langsung.", false);
            showPage("Chat");
        });
        area.addView(composer);
    }

    private void showAttachmentOptions() {
        String[] options = {"Pilih gambar", "Ambil foto", "Pilih file"};
        new AlertDialog.Builder(this).setTitle("Tambahkan lampiran")
            .setItems(options, (dialog, which) -> {
                try {
                    if (which == 0) {
                        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        pick.addCategory(Intent.CATEGORY_OPENABLE);
                        pick.setType("image/*");
                        startActivityForResult(pick, REQ_IMAGE);
                    } else if (which == 1) {
                        Intent camera = new Intent("android.media.action.IMAGE_CAPTURE");
                        startActivityForResult(camera, REQ_CAMERA);
                    } else {
                        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        pick.addCategory(Intent.CATEGORY_OPENABLE);
                        pick.setType("*/*");
                        startActivityForResult(pick, REQ_FILE);
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Aplikasi untuk tindakan ini tidak tersedia.", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private void startVoiceInput() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC_PERMISSION);
            return;
        }
        launchVoiceRecognizer();
    }

    private void launchVoiceRecognizer() {
        try {
            Intent voice = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
            voice.putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan pesan untuk JC Assistant");
            startActivityForResult(voice, REQ_VOICE);
        } catch (Exception e) {
            Toast.makeText(this, "Layanan pengenalan suara tidak tersedia.", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_MIC_PERMISSION && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            launchVoiceRecognizer();
        } else if (requestCode == REQ_MIC_PERMISSION) {
            Toast.makeText(this, "Izin mikrofon diperlukan untuk input suara.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == REQ_VOICE) {
            ArrayList<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (words != null && !words.isEmpty() && activeInput != null) activeInput.setText(words.get(0));
        } else if (requestCode == REQ_IMAGE || requestCode == REQ_FILE) {
            Uri uri = data.getData();
            if (uri != null) {
                try { getContentResolver().takePersistableUriPermission(uri, data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION); }
                catch (Exception ignored) { }
                String label = requestCode == REQ_IMAGE ? "Gambar dipilih: " : "File dipilih: ";
                store.addMessage(label + uri.getLastPathSegment(), true);
                Toast.makeText(this, "Lampiran dipilih. Pengiriman ke AI menunggu integrasi provider.", Toast.LENGTH_LONG).show();
                showPage("Chat");
            }
        } else if (requestCode == REQ_CAMERA) {
            store.addMessage("Foto diambil. Pengiriman ke AI menunggu integrasi provider.", true);
            Toast.makeText(this, "Foto berhasil diambil.", Toast.LENGTH_SHORT).show();
            showPage("Chat");
        }
    }

    private void showHistory() {
        LinearLayout pageBox = pageBox();
        pageBox.addView(text("Riwayat percakapan", 21, dark, true));
        pageBox.addView(text("Disimpan secara lokal di perangkat ini.", 12, mocha, false));
        List<JSONObject> items = store.getMessages();
        if (items.isEmpty()) pageBox.addView(emptyState("Belum ada riwayat", "Pesan yang kamu kirim akan muncul di sini."));
        else {
            for (JSONObject item : items) {
                String prefix = item.optBoolean("user") ? "Kamu" : "JC Assistant";
                TextView row = text(prefix + "\n" + item.optString("text"), 13, dark, false);
                row.setPadding(14, 12, 14, 12);
                row.setBackground(cardBackground());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = 9;
                pageBox.addView(row, lp);
            }
            TextView clear = action("Bersihkan semua riwayat");
            clear.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Hapus semua riwayat?")
                .setMessage("Tindakan ini tidak dapat dibatalkan.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    store.clearMessages();
                    showPage("Riwayat");
                }).show());
            pageBox.addView(clear);
        }
    }

    private void showProjects() {
        LinearLayout pageBox = pageBox();
        pageBox.addView(text("Proyek", 21, dark, true));
        pageBox.addView(text("Kelompokkan ide dan pekerjaan dalam satu tempat.", 12, mocha, false));
        TextView create = action("+ Buat proyek");
        create.setOnClickListener(v -> {
            EditText field = new EditText(this);
            field.setHint("Nama proyek");
            new AlertDialog.Builder(this).setTitle("Proyek baru").setView(field)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (d, w) -> {
                    String name = field.getText().toString().trim();
                    if (!name.isEmpty()) {
                        store.addProject(name);
                        showPage("Proyek");
                    }
                }).show();
        });
        pageBox.addView(create);
        List<String> projects = store.getProjects();
        if (projects.isEmpty()) pageBox.addView(emptyState("Belum ada proyek", "Tekan Buat proyek untuk memulai."));
        for (String name : projects) {
            TextView item = text("▣  " + name, 15, dark, true);
            item.setPadding(15, 17, 15, 17);
            item.setBackground(cardBackground());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = 9;
            pageBox.addView(item, lp);
        }
    }

    private void showSettings() {
        LinearLayout pageBox = pageBox();
        pageBox.addView(text("Pengaturan", 21, dark, true));
        pageBox.addView(text("Atur pengalaman JC Assistant.", 12, mocha, false));
        TextView themeRow = action("Tema tampilan\n" + theme);
        themeRow.setOnClickListener(v -> {
            String[] choices = {"Colossal Premium", "HyperOS", "LineageOS", "iOS Liquid Glass Morphism", "One UI"};
            new AlertDialog.Builder(this).setTitle("Pilih tema").setItems(choices, (d, which) -> {
                theme = choices[which];
                store.setTheme(theme);
                applyPalette();
                buildShell();
                showPage("Pengaturan");
            }).show();
        });
        pageBox.addView(themeRow);
        TextView language = action("Bahasa\n" + store.getLanguage());
        language.setOnClickListener(v -> {
            store.setLanguage("Indonesia".equals(store.getLanguage()) ? "English" : "Indonesia");
            buildShell();
            showPage("Pengaturan");
        });
        pageBox.addView(language);

        addPreference(pageBox, "Gaya jawaban", "answer_style",
            new String[]{"Seimbang", "Ramah", "Profesional", "Ringkas"});
        addPreference(pageBox, "Panjang jawaban", "answer_length",
            new String[]{"Singkat", "Seimbang", "Detail"});
        addPreference(pageBox, "Format jawaban", "answer_format",
            new String[]{"Otomatis", "Markdown", "Teks biasa"});
        addPreference(pageBox, "Kecepatan suara", "voice_rate",
            new String[]{"Lambat", "Normal", "Cepat"});
        TextView voiceRead = action("Bacakan jawaban: " + store.getOption("read_aloud", "Tidak"));
        voiceRead.setOnClickListener(v -> {
            store.setOption("read_aloud", "Ya".equals(store.getOption("read_aloud", "Tidak")) ? "Tidak" : "Ya");
            showPage("Pengaturan");
        });
        pageBox.addView(voiceRead);

        TextView bug = action("Laporkan bug");
        bug.setOnClickListener(v -> sendEmail("Laporan Bug JC Assistant"));
        pageBox.addView(bug);
        TextView request = action("Permintaan fitur");
        request.setOnClickListener(v -> sendEmail("Permintaan Fitur JC Assistant"));
        pageBox.addView(request);
        pageBox.addView(action("Tentang JC Assistant\nVersi 1.0.0 • Create By: Avai d Erlangga"));
        TextView notice = text("Privasi: percakapan dan proyek disimpan lokal pada perangkat. Lampiran dan input suara tersedia di antarmuka; pengiriman ke AI dan Voice Mode realtime menunggu konfigurasi penyedia AI.", 12, mocha, false);
        notice.setPadding(14, 14, 14, 14);
        notice.setBackground(cardBackground());
        pageBox.addView(notice);
    }

    private void addPreference(LinearLayout box, String label, String key, String[] choices) {
        TextView row = action(label + "\n" + store.getOption(key, choices[0]));
        row.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(label)
            .setItems(choices, (d, which) -> {
                store.setOption(key, choices[which]);
                showPage("Pengaturan");
            }).show());
        box.addView(row);
    }

    private void applyPalette() {
        if ("HyperOS".equals(theme)) {
            ivory = Color.rgb(241, 245, 249); dark = Color.rgb(23, 37, 84);
            orange = Color.rgb(37, 99, 235); mocha = Color.rgb(30, 64, 175);
        } else if ("LineageOS".equals(theme)) {
            ivory = Color.rgb(241, 248, 233); dark = Color.rgb(16, 42, 29);
            orange = Color.rgb(46, 125, 50); mocha = Color.rgb(51, 105, 30);
        } else if ("iOS Liquid Glass Morphism".equals(theme)) {
            ivory = Color.rgb(240, 244, 250); dark = Color.rgb(16, 24, 39);
            orange = Color.rgb(79, 131, 204); mocha = Color.rgb(51, 91, 145);
        } else if ("One UI".equals(theme)) {
            ivory = Color.rgb(247, 241, 255); dark = Color.rgb(33, 23, 46);
            orange = Color.rgb(123, 74, 178); mocha = Color.rgb(85, 55, 123);
        } else {
            ivory = Color.rgb(255, 248, 240); dark = Color.rgb(26, 15, 10);
            orange = Color.rgb(194, 65, 12); mocha = Color.rgb(74, 44, 26);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(dark);
            getWindow().setNavigationBarColor(dark);
        }
    }

    private void sendEmail(String subject) {
        try {
            Intent email = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:imjacknotjek@gmail.com"));
            email.putExtra(Intent.EXTRA_SUBJECT, subject);
            startActivity(Intent.createChooser(email, "Kirim email"));
        } catch (Exception e) {
            Toast.makeText(this, "Aplikasi email tidak tersedia.", Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout pageBox() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 20, 18, 22);
        scroll.addView(box);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        return box;
    }

    private TextView emptyState(String title, String description) {
        TextView view = text(title + "\n" + description, 14, mocha, false);
        view.setGravity(Gravity.CENTER);
        view.setPadding(20, 30, 20, 30);
        return view;
    }

    private TextView action(String label) {
        TextView view = text(label, 14, dark, true);
        view.setPadding(15, 15, 15, 15);
        view.setBackground(cardBackground());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = 12;
        view.setLayoutParams(lp);
        return view;
    }

    private TextView tool(String label) {
        TextView view = text(label, 17, mocha, true);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private GradientDrawable cardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(18);
        bg.setStroke(1, Color.rgb(235, 222, 210));
        return bg;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setOnLongClickListener(v -> {
            String[] choices = {"Salin teks", "Bagikan teks", "Suka"};
            new AlertDialog.Builder(this).setItems(choices, (dialog, which) -> {
                if (which == 0) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(ClipData.newPlainText("JC Assistant", value));
                    Toast.makeText(this, "Teks disalin.", Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(Intent.EXTRA_TEXT, value);
                    startActivity(Intent.createChooser(share, "Bagikan"));
                } else Toast.makeText(this, "Terima kasih atas penilaianmu.", Toast.LENGTH_SHORT).show();
            }).show();
            return true;
        });
        return view;
    }

    private void addBubble(LinearLayout target, String value, boolean user) {
        TextView bubble = text(value, 14, user ? Color.WHITE : dark, false);
        bubble.setPadding(15, 12, 15, 12);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(user ? orange : Color.WHITE);
        bg.setCornerRadius(20);
        bubble.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            user ? (int)(getResources().getDisplayMetrics().widthPixels * .78f) : -1, -2);
        params.gravity = user ? Gravity.RIGHT : Gravity.LEFT;
        params.bottomMargin = 10;
        target.addView(bubble, params);
    }
}
