package com.mostafa.simon;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final int[] base = {Color.parseColor("#2E7D32"), Color.parseColor("#C62828"), Color.parseColor("#F9A825"), Color.parseColor("#1565C0")};
    final int[] light = {Color.parseColor("#A5D6A7"), Color.parseColor("#EF9A9A"), Color.parseColor("#FFF59D"), Color.parseColor("#90CAF9")};
    final Button[] pads = new Button[4];
    final List<Integer> seq = new ArrayList<Integer>();
    final Handler handler = new Handler();
    final Random rnd = new Random();
    int pos = 0;
    boolean playing = false, accepting = false;
    TextView status;
    Button start;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Simon Memory", "لعبة تتبع الألوان"));
        sp = getSharedPreferences("s", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        status = new TextView(this);
        status.setTextSize(20);
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 2; c++) {
                final int i = r * 2 + c;
                Button p = new Button(this);
                p.setBackgroundColor(base[i]);
                p.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { press(i); } });
                pads[i] = p;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(140), 1);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(p, lp);
            }
            root.addView(row);
        }
        start = new Button(this);
        start.setText(t("Start", "ابدأ"));
        start.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { newGame(); } });
        root.addView(start);
        setContentView(root);
        status.setText(t("Best level: ", "أعلى مستوى: ") + sp.getInt("best", 0));
    }

    void newGame() {
        handler.removeCallbacksAndMessages(null);
        seq.clear();
        playing = true;
        start.setEnabled(false);
        nextRound();
    }

    void nextRound() {
        accepting = false;
        seq.add(rnd.nextInt(4));
        pos = 0;
        status.setText(t("Level ", "المستوى ") + seq.size() + " - " + t("watch...", "اتفرج..."));
        for (int i = 0; i < seq.size(); i++) {
            final int pad = seq.get(i);
            final boolean last = i == seq.size() - 1;
            handler.postDelayed(new Runnable() { public void run() { flash(pad); } }, 800 + i * 700L);
            if (last) {
                handler.postDelayed(new Runnable() {
                    public void run() {
                        accepting = true;
                        status.setText(t("Level ", "المستوى ") + seq.size() + " - " + t("your turn", "دورك"));
                    }
                }, 800 + i * 700L + 450);
            }
        }
    }

    void flash(final int i) {
        pads[i].setBackgroundColor(light[i]);
        handler.postDelayed(new Runnable() { public void run() { pads[i].setBackgroundColor(base[i]); } }, 350);
    }

    void press(int i) {
        if (!playing || !accepting) return;
        flash(i);
        if (seq.get(pos) != i) {
            int reached = seq.size() - 1;
            if (reached > sp.getInt("best", 0)) sp.edit().putInt("best", reached).apply();
            status.setText(t("Game over. You reached level ", "خسرت. وصلت للمستوى ") + reached + "\n" + t("Best: ", "الأفضل: ") + sp.getInt("best", 0));
            playing = false;
            accepting = false;
            start.setEnabled(true);
            start.setText(t("Play again", "العب تاني"));
            return;
        }
        pos++;
        if (pos == seq.size()) {
            accepting = false;
            handler.postDelayed(new Runnable() { public void run() { nextRound(); } }, 700);
        }
    }

    @Override
    protected void onPause() {
        handler.removeCallbacksAndMessages(null);
        for (int i = 0; i < 4; i++) pads[i].setBackgroundColor(base[i]);
        if (playing) {
            playing = false;
            accepting = false;
            start.setEnabled(true);
            start.setText(t("Play again", "العب تاني"));
        }
        super.onPause();
    }
}
