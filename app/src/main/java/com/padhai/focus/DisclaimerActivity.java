package com.padhai.focus;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class DisclaimerActivity extends Activity {
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    if (getSharedPreferences("f", MODE_PRIVATE).getBoolean("agreed", false)) { open(); return; }
    int d = (int) getResources().getDisplayMetrics().density;
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(20 * d, 24 * d, 20 * d, 24 * d);
    text(l, "ज़रूरी सूचना (Disclaimer)", 22);
    text(l, "Padhai Focus पढ़ाई के समय आपको चुने हुए apps से दूर रखता है।\n\n"
      + "यह app क्या करता है:\n"
      + "• Timer चलते समय आपके चुने हुए apps खुलने नहीं देता, और आपको home screen पर भेज देता है।\n"
      + "• उस दौरान Settings, Play Store और app install/uninstall भी बंद रहते हैं।\n"
      + "• Block हुआ app खोलने की कोशिश पर timer में 5 मिनट जुड़ सकते हैं। बचा हुआ समय 24 घंटे से ज़्यादा नहीं होता।\n"
      + "• Timer शुरू होने के बाद app में उसे रोकने का कोई button नहीं है।\n\n"
      + "Permission:\n"
      + "• App को Accessibility permission चाहिए। इससे उसे पता चलता है कि कौन-सा app खुला है।\n"
      + "• App के पास internet permission नहीं है।\n\n"
      + "ध्यान रखें:\n"
      + "• Calls वाला आपका default app block सूची में नहीं आता।\n"
      + "• UPI, बैंक, नक्शा या दवा की याद दिलाने वाले ज़रूरी apps को block न करें।\n"
      + "• पहली बार 1 मिनट का timer लगाकर जाँच लें।", 16);
    Button yes = new Button(this); yes.setText("मैं समझ गया, आगे बढ़ें"); l.addView(yes);
    yes.setOnClickListener(v -> { getSharedPreferences("f", MODE_PRIVATE).edit().putBoolean("agreed", true).apply(); open(); });
    Button no = new Button(this); no.setText("बाहर जाएँ"); LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-1, -2); gap.topMargin = 20 * d; l.addView(no, gap);
    no.setOnClickListener(v -> finish());
    ScrollView s = new ScrollView(this); s.addView(l); setContentView(s);
  }

  void text(LinearLayout l, String t, int size) {
    TextView v = new TextView(this); v.setText(t); v.setTextSize(size); v.setPadding(0, 0, 0, size); l.addView(v);
  }

  void open() { startActivity(new Intent(this, MainActivity.class)); finish(); }
}
