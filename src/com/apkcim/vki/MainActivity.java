package com.apkcim.vki;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkcim.uikit.Ui;

/**
 * VKİ ve İdeal Kilo — vücut kitle indeksi (WHO sınıfları), sağlıklı kilo aralığı,
 * bazal metabolizma (Mifflin-St Jeor) ve günlük kalori ihtiyacı. APKCIM, com.apkcim.vki.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFFD62839, C2 = 0xFFF0544F;
    private static final int DARK = 0xFF102A33, GOLD = 0xFFFFC857;

    private Ui ui;
    private EditText kilo, boy, yas;
    private final TextView[] cins = new TextView[2];
    private final TextView[] akt = new TextView[4];
    private final int[] aktCarpan = {12, 1375, 155, 1725}; // /1000
    private final String[] aktLabel = {"Hareketsiz", "Az", "Orta", "Çok"};
    private int cIdx = 0, aIdx = 1;
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKCIM · Sağlık", "VKİ ve İdeal Kilo",
                "Vücut kitle indeksinizi, sağlıklı kilo aralığınızı, bazal metabolizmanızı ve günlük kalori ihtiyacınızı hesaplayın.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        LinearLayout row = ui.row();
        LinearLayout c1 = ui.col(), c2 = ui.col(), c3 = ui.col();
        c1.addView(ui.tv("Kilo (kg)", 13, ui.muted, false));
        kilo = (EditText) ui.input("Ör: 72", false);
        c1.addView(kilo, ui.match(6));
        c2.addView(ui.tv("Boy (cm)", 13, ui.muted, false));
        boy = (EditText) ui.input("Ör: 175", false);
        c2.addView(boy, ui.match(6));
        c3.addView(ui.tv("Yaş", 13, ui.muted, false));
        yas = (EditText) ui.input("Ör: 30", false);
        c3.addView(yas, ui.match(6));
        LinearLayout.LayoutParams l1 = ui.weight(1f), l2 = ui.weight(1f), l3 = ui.weight(1f);
        l1.rightMargin = ui.dp(8); l2.rightMargin = ui.dp(8);
        row.addView(c1, l1); row.addView(c2, l2); row.addView(c3, l3);
        form.addView(row);

        form.addView(ui.tv("Cinsiyet", 13, ui.muted, false), ui.match(12));
        LinearLayout cr = ui.row();
        String[] cs = {"Kadın", "Erkek"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(cs[i], i == 0, ui.turkuaz);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { cIdx = idx; paint(); } });
            cins[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            cr.addView(c, lp);
        }
        form.addView(cr);

        form.addView(ui.tv("Günlük hareket düzeyi", 13, ui.muted, false), ui.match(12));
        LinearLayout ar = ui.row();
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView c = ui.chip(aktLabel[i], i == 1, ui.kirmizi);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { aIdx = idx; paint(); } });
            akt[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            ar.addView(c, lp);
        }
        form.addView(ar);
        body.addView(form);

        TextView calc = ui.button("VKİ ve kaloriyi hesapla", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("VKİ sınıfları (WHO)", 16, ui.ink, true));
        rules.addView(ui.kv("18,5 altı", "Zayıf", ui.ink, true));
        rules.addView(ui.kv("18,5 – 24,9", "Normal", ui.ink, true));
        rules.addView(ui.kv("25,0 – 29,9", "Fazla kilolu", ui.ink, true));
        rules.addView(ui.kv("30,0 – 34,9", "Obez (1. sınıf)", ui.ink, true));
        rules.addView(ui.kv("35,0 – 39,9", "Obez (2. sınıf)", ui.ink, true));
        rules.addView(ui.kv("40 ve üzeri", "Morbid obez", ui.ink, true));
        rules.addView(ui.tv("VKİ = kilo ÷ boy² (metre). VKİ; kas kütlesi yüksek sporcularda yanıltıcı olabilir, 18 yaş altında ve hamilelikte kullanılmaz. Bazal metabolizma Mifflin-St Jeor formülüyle, günlük kalori ihtiyacı hareket katsayısıyla hesaplanır. Bu uygulama tıbbi tanı koymaz; beslenme veya kilo hedefleriniz için hekim ya da diyetisyene danışın.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        setContentView(ui.scroll(root));
        paint();
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == cIdx;
            cins[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            cins[i].setBackground(on ? ui.rd(ui.turkuaz, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            cins[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        }
        for (int i = 0; i < 4; i++) {
            boolean on = i == aIdx;
            akt[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            akt[i].setBackground(on ? ui.rd(ui.kirmizi, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            akt[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        }
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB9CBD0, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(android.view.Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double kg = Ui.parse(kilo.getText().toString());
        double cm = Ui.parse(boy.getText().toString());
        double age = Ui.parse(yas.getText().toString());
        if (Double.isNaN(kg) || kg < 25 || kg > 350) { ui.toast("Kilo 25–350 kg arasında olmalı"); return; }
        if (Double.isNaN(cm) || cm < 100 || cm > 250) { ui.toast("Boy 100–250 cm arasında olmalı"); return; }
        if (Double.isNaN(age) || age < 18 || age > 100) { ui.toast("Yaş 18–100 arasında olmalı"); return; }
        double m = cm / 100.0;
        double vki = kg / (m * m);
        String sinif;
        int renk;
        if (vki < 18.5) { sinif = "Zayıf"; renk = 0xFF60A5FA; }
        else if (vki < 25) { sinif = "Normal"; renk = 0xFF34D399; }
        else if (vki < 30) { sinif = "Fazla kilolu"; renk = 0xFFFACC15; }
        else if (vki < 35) { sinif = "Obez (1. sınıf)"; renk = 0xFFFB923C; }
        else if (vki < 40) { sinif = "Obez (2. sınıf)"; renk = 0xFFF87171; }
        else { sinif = "Morbid obez"; renk = 0xFFEF4444; }
        double alt = 18.5 * m * m, ust = 24.9 * m * m;
        double bmr = 10 * kg + 6.25 * cm - 5 * age + (cIdx == 1 ? 5 : -161);
        double tdee = bmr * aktCarpan[aIdx] / 1000.0;

        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv("VÜCUT KİTLE İNDEKSİNİZ", 11.5f, 0xFFB9CBD0, true));
        LinearLayout pr = ui.row();
        TextView val = ui.tv(Ui.num(vki, 1), 36, GOLD, true);
        pr.addView(val, ui.weight(1f));
        TextView tag = ui.tv(sinif, 13, DARK, true);
        tag.setBackground(ui.rd(renk, 20));
        tag.setPadding(ui.dp(12), ui.dp(6), ui.dp(12), ui.dp(6));
        pr.addView(tag);
        panel.addView(pr, ui.match(4));
        panel.addView(ui.divider());
        kv(panel, "Sağlıklı kilo aralığı", Ui.num(alt, 1) + " – " + Ui.num(ust, 1) + " kg", 0xFFFFFFFF, true);
        kv(panel, "Bazal metabolizma (BMR)", Ui.num(bmr, 0) + " kcal", 0xFFFFFFFF, false);
        kv(panel, "Günlük kalori ihtiyacı", Ui.num(tdee, 0) + " kcal", GOLD, true);
        out.addView(panel);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("Ayrıntılı döküm", 15.5f, ui.ink, true));
        tc.addView(ui.kv("Boy (m)", Ui.num(m, 2) + " m", ui.ink, false));
        tc.addView(ui.kv("Kilo", Ui.num(kg, 1) + " kg", ui.ink, false));
        tc.addView(ui.kv("VKİ", Ui.num(vki, 1) + " · " + sinif, ui.ink, true));
        tc.addView(ui.kv("İdeal kilo (VKİ 18,5–24,9)", Ui.num(alt, 1) + " – " + Ui.num(ust, 1) + " kg", ui.ink, false));
        tc.addView(ui.kv("Bazal metabolizma", Ui.num(bmr, 0) + " kcal/gün", ui.ink, false));
        tc.addView(ui.kv("Hareket katsayısı", aktLabel[aIdx] + " (×" + Ui.num(aktCarpan[aIdx] / 1000.0, 3) + ")", ui.ink, false));
        tc.addView(ui.kv("Günlük kalori ihtiyacı", Ui.num(tdee, 0) + " kcal/gün", ui.ink, false));
        tc.addView(ui.tv("Mifflin-St Jeor: erkek 10×kilo + 6,25×boy − 5×yaş + 5; kadın aynı formül −161. Bazal metabolizma dinlenirken harcanan enerji, günlük ihtiyaç bunun hareket katsayısıyla çarpımıdır.", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }
}
