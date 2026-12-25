package com.jackmiller.com;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(26, 15, 10));
        getWindow().setNavigationBarColor(Color.rgb(26, 15, 10));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.rgb(26, 15, 10));

        TextView logo = new TextView(this);
        logo.setText("JC");
        logo.setTextColor(Color.rgb(255, 248, 240));
        logo.setTextSize(34);
        logo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(194, 65, 12));
        shape.setCornerRadius(34);
        logo.setBackground(shape);
        root.addView(logo, new LinearLayout.LayoutParams(112, 112));

        TextView title = new TextView(this);
        title.setText("JC Assistant");
        title.setTextColor(Color.rgb(255, 248, 240));
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = 22;
        root.addView(title, titleParams);

        TextView credit = new TextView(this);
        credit.setText("Create By : Avai d Erlangga");
        credit.setTextColor(Color.rgb(205, 180, 160));
        credit.setTextSize(12);
        credit.setGravity(Gravity.CENTER);
        root.addView(credit);

        setContentView(root);
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(650).start();
        root.postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2000);
    }
}
