package com.jackmiller.com;

import android.app.Activity;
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

public class MainActivity extends Activity {
    private final int ivory = Color.rgb(255, 248, 240);
    private final int dark = Color.rgb(26, 15, 10);
    private final int orange = Color.rgb(194, 65, 12);
    private LinearLayout messages;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ivory);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(20, 16, 20, 16);
        header.setBackgroundColor(dark);
        TextView brand = text("JC Assistant", 20, ivory, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView version = text("1.0.0", 12, Color.rgb(220, 190, 165), false);
        header.addView(version);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(18, 22, 18, 22);
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        addBubble("Halo! Aku JC Assistant. Ruang kerja AI kamu sedang disiapkan.", false);

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(12, 10, 12, 10);
        composer.setBackgroundColor(Color.WHITE);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setHint("Tulis pesan...");
        input.setPadding(14, 8, 14, 8);
        GradientDrawable field = new GradientDrawable();
        field.setColor(ivory);
        field.setCornerRadius(28);
        input.setBackground(field);
        composer.addView(input, new LinearLayout.LayoutParams(0, -2, 1));

        TextView send = text("Kirim", 14, Color.WHITE, true);
        send.setGravity(Gravity.CENTER);
        send.setPadding(18, 13, 18, 13);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setColor(orange);
        sendBg.setCornerRadius(26);
        send.setBackground(sendBg);
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(-2, -2);
        sendParams.leftMargin = 8;
        composer.addView(send, sendParams);
        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                addBubble(message, true);
                input.setText("");
                addBubble("Integrasi AI belum diaktifkan. Hubungkan penyedia AI dan API key untuk mendapatkan jawaban langsung.", false);
            }
        });
        root.addView(composer);
        setContentView(root);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private void addBubble(String value, boolean user) {
        TextView bubble = text(value, 15, user ? Color.WHITE : dark, false);
        bubble.setPadding(16, 13, 16, 13);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(user ? orange : Color.WHITE);
        bg.setCornerRadius(22);
        bubble.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            user ? (int)(getResources().getDisplayMetrics().widthPixels * .78f) : -1, -2);
        params.gravity = user ? Gravity.RIGHT : Gravity.LEFT;
        params.bottomMargin = 12;
        messages.addView(bubble, params);
    }
}
