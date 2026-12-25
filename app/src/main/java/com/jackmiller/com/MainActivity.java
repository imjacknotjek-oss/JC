package com.jackmiller.com;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private final int ivory = Color.rgb(255, 248, 240);
    private final int dark = Color.rgb(26, 15, 10);
    private final int orange = Color.rgb(194, 65, 12);
    private final int mocha = Color.rgb(74, 44, 26);
    private LocalStore store;
    private LinearLayout root;
    private LinearLayout content;
    private String page = "Chat";
    private String theme = "Colossal Premium";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new LocalStore(this);
        theme = store.getTheme();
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
        for (String item : pages) {
            TextView tab = text(item, 11, mocha, true);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(3, 13, 3, 13);
            nav.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
            tab.setOnClickListener(v -> showPage(item));
        }
        root.addView(nav);
        setContentView(root);
    }

    private void showPage(String selected) {
        page = selected;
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

        TextView heading = text("Percakapan baru", 21, dark, true);
        area.addView(heading);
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
            for (JSONObject item : history) {
                addBubble(messages, item.optString("text"), item.optBoolean("user"));
            }
        }

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(10, 8, 10, 8);
        GradientDrawable composerBg = new GradientDrawable();
        composerBg.setColor(Color.WHITE);
        composerBg.setCornerRadius(24);
        composer.setBackground(composerBg);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(14);
        input.setHint("Tulis pesan...");
        input.setPadding(12, 7, 12, 7);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(ivory);
        inputBg.setCornerRadius(20);
        input.setBackground(inputBg);
        composer.addView(input, new LinearLayout.LayoutParams(0, -2, 1));

        TextView send = text("↑", 21, Color.WHITE, true);
        send.setGravity(Gravity.CENTER);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setColor(orange);
        sendBg.setCornerRadius(22);
        send.setBackground(sendBg);
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(44, 44);
        sendParams.leftMargin = 8;
        composer.addView(send, sendParams);
        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (message.isEmpty()) return;
            store.addMessage(message, true);
            store.addMessage("Integrasi AI belum aktif. Pesanmu tersimpan di perangkat. Pilih penyedia AI dan konfigurasi API secara aman untuk mengaktifkan jawaban langsung.", false);
            showPage("Chat");
        });
        area.addView(composer);
    }

    private void showHistory() {
        LinearLayout pageBox = pageBox();
        pageBox.addView(text("Riwayat percakapan", 21, dark, true));
        pageBox.addView(text("Disimpan secara lokal di perangkat ini.", 12, mocha, false));
        List<JSONObject> items = store.getMessages();
        if (items.isEmpty()) {
            pageBox.addView(emptyState("Belum ada riwayat", "Pesan yang kamu kirim akan muncul di sini."));
        } else {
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
            String[] choices = {"Colossal Premium", "HyperOS", "LineageOS", "iOS Liquid Glass", "One UI"};
            new AlertDialog.Builder(this).setTitle("Pilih tema").setItems(choices, (d, which) -> {
                theme = choices[which];
                store.setTheme(theme);
                showPage("Pengaturan");
            }).show();
        });
        pageBox.addView(themeRow);
        TextView language = action("Bahasa\n" + store.getLanguage());
        language.setOnClickListener(v -> {
            String next = "Indonesia".equals(store.getLanguage()) ? "English" : "Indonesia";
            store.setLanguage(next);
            showPage("Pengaturan");
        });
        pageBox.addView(language);
        TextView about = action("Tentang JC Assistant\nVersi 1.0.0 • Create By: Avai d Erlangga");
        pageBox.addView(about);
        TextView notice = text("Privasi: percakapan dan proyek disimpan lokal pada perangkat. Fitur AI, sinkronisasi, lampiran, dan voice belum aktif pada build fondasi ini.", 12, mocha, false);
        notice.setPadding(14, 14, 14, 14);
        notice.setBackground(cardBackground());
        pageBox.addView(notice);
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
