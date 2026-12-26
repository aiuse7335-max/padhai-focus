package com.padhai.focus;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
  float part = 1f;
  class Ring extends TextView {
    android.graphics.Paint q = new android.graphics.Paint(1);
    Ring(Context c) { super(c); }
    @Override protected void onDraw(android.graphics.Canvas c) {
      float w = 36, r = Math.min(getWidth(), getHeight()) / 2f - w, x = getWidth() / 2f, y = getHeight() / 2f;
      q.setStyle(android.graphics.Paint.Style.STROKE); q.setStrokeWidth(w); q.setStrokeCap(android.graphics.Paint.Cap.ROUND);
      q.setColor(0x33FFFFFF); c.drawCircle(x, y, r, q);
      q.setColor(0xFFFFC857); c.drawArc(x - r, y - r, x + r, y + r, -90, 360 * part, false, q);
      super.onDraw(c);
    }
  }
  SharedPreferences p; TextView time; LinearLayout wheels, presets; NumberPicker[] np = new NumberPicker[3]; Button pick, start, bgButton, perm; ImageView bg;
  Handler h = new Handler(Looper.getMainLooper());
  Runnable tick = new Runnable() { public void run() {
    long s = Math.max(0, (p.getLong("end", 0) - System.currentTimeMillis() + 999) / 1000);
    time.setText(s >= 3600 ? String.format(Locale.US, "%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format(Locale.US, "%02d:%02d", s / 60, s % 60));
    time.setTextSize(s >= 3600 ? 44 : 56);
    part = s == 0 ? 1f : Math.min(1f, s * 1000f / p.getLong("total", 1)); time.invalidate(); pick.setAlpha(s == 0 ? 1f : 0.4f); start.setAlpha(s == 0 ? 1f : 0.4f); pick.setEnabled(s == 0); bgButton.setEnabled(s == 0); bgButton.setAlpha(s == 0 ? 1f : 0.4f); start.setEnabled(s == 0); time.setVisibility(s > 0 ? View.VISIBLE : View.GONE); wheels.setVisibility(s > 0 ? View.GONE : View.VISIBLE); presets.setVisibility(s > 0 ? View.GONE : View.VISIBLE);
    String on = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
    perm.setVisibility(on != null && on.contains(getPackageName()) ? View.GONE : View.VISIBLE);
    h.postDelayed(this, 500);
  }};

  Button button(LinearLayout l, String t, View.OnClickListener c) {
    Button b = new Button(this); b.setText(t); b.setOnClickListener(c);
    b.setAllCaps(false); b.setTextSize(18); b.setTextColor(0xFF08231C);
    android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
    g.setCornerRadius(80); g.setColor(0x26FFFFFF); g.setStroke(3, 0x66FFFFFF); b.setTextColor(0xFFFFFFFF); b.setPadding(0, 36, 0, 36); b.setBackground(g);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 24, 0, 0); l.addView(b, lp); return b;
  }

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    p = getSharedPreferences("f", MODE_PRIVATE);
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 48, 48, 48);
    
    TextView head = new TextView(this); head.setText("PADHAI KAR, PADHNE KA TIME HO GAYA HAI"); head.setPadding(32, 48, 32, 48); head.setTextSize(28); head.setTextColor(0xFFFF2D2D); head.setShadowLayer(32, 0, 0, 0xFFFF0000); head.setGravity(17); l.addView(head);
    time = new Ring(this); time.setTextSize(56); time.setTextColor(0xFFFFFFFF); time.setTypeface(null, 1); time.setGravity(17); l.addView(time, new LinearLayout.LayoutParams(-1, (int) (260 * getResources().getDisplayMetrics().density)));
    wheels = new LinearLayout(this); wheels.setGravity(17);
    int[] max = {24, 59, 59}; String[] unit = {"Hours", "Minutes", "Seconds"};
    for (int i = 0; i < 3; i++) {
      LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setGravity(17);
      TextView u = new TextView(this); u.setText(unit[i]); u.setTextColor(0xFF9E9E9E); u.setGravity(17); col.addView(u);
      np[i] = new NumberPicker(this); np[i].setMaxValue(max[i]);
      String[] shown = new String[max[i] + 1];
      for (int v = 0; v <= max[i]; v++) shown[v] = String.format(Locale.US, "%02d", v);
      np[i].setDisplayedValues(shown);
      if (android.os.Build.VERSION.SDK_INT >= 29) { np[i].setTextSize(90); np[i].setTextColor(0xFFFFFFFF); }
      np[i].setOnTouchListener((v, e) -> { v.getParent().requestDisallowInterceptTouchEvent(true); return false; });
      col.addView(np[i]); wheels.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
    }
    np[1].setValue(30); l.addView(wheels);
    presets = new LinearLayout(this); presets.setGravity(17);
    int d = (int) getResources().getDisplayMetrics().density;
    for (int m : new int[]{10, 15, 30}) {
      Button c = new Button(this); c.setText("00:" + m + ":00"); c.setTextColor(0xFFFFFFFF); c.setTextSize(14); c.setPadding(0, 0, 0, 0); c.setSingleLine(true);
      android.graphics.drawable.GradientDrawable o = new android.graphics.drawable.GradientDrawable();
      o.setShape(android.graphics.drawable.GradientDrawable.OVAL); o.setColor(0xFF4C4C4C); c.setBackground(o);
      c.setOnClickListener(v -> { np[0].setValue(0); np[1].setValue(m); np[2].setValue(0); });
      LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(92 * d, 92 * d); cp.setMargins(8 * d, 16 * d, 8 * d, 8 * d);
      presets.addView(c, cp);
    }
    l.addView(presets);
    pick = button(l, "Apps chuno", v -> choose());
    l.removeView(pick); pick.setText("+ Apps"); pick.setPadding(48, 16, 48, 16);
    bgButton = button(l, "BG BADLO", v -> changeBg());
    l.removeView(bgButton); bgButton.setPadding(48, 16, 48, 16);
    LinearLayout top = new LinearLayout(this);
    top.addView(bgButton, new LinearLayout.LayoutParams(-2, -2));
    top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    top.addView(pick, new LinearLayout.LayoutParams(-2, -2));
    l.addView(top, 0);
    if (getActionBar() != null) getActionBar().hide();
    TextView appName = new TextView(this); appName.setText("PADHAI FOCUS"); appName.setTextSize(32); appName.setTextColor(0xFFFFFFFF); appName.setGravity(17); appName.setPadding(0, 0, 0, 32);
    l.addView(appName, 0);
    perm = button(l, "Permission on karo", v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    perm.setTextSize(14); perm.setMinHeight(0); perm.setMinimumHeight(0); perm.setMinWidth(0); perm.setMinimumWidth(0); perm.setPadding(40, 16, 40, 16);
    LinearLayout.LayoutParams small = new LinearLayout.LayoutParams(-2, -2); small.gravity = android.view.Gravity.CENTER_HORIZONTAL; small.topMargin = 24; perm.setLayoutParams(small);
    start = button(l, "Start", v -> begin());
    android.graphics.drawable.GradientDrawable go = new android.graphics.drawable.GradientDrawable();
    go.setColor(0xFF0381FE); go.setCornerRadius(80); start.setBackground(go); start.setTextColor(0xFFFFFFFF); start.setTypeface(null, 1);
    ScrollView sv = new ScrollView(this); sv.setFillViewport(true); sv.addView(l);
    FrameLayout frame = new FrameLayout(this); frame.setBackgroundColor(0xFF000000);
    bg = new ImageView(this); showBg();
    frame.addView(bg, -1, -1); frame.addView(sv, -1, -1); setContentView(frame);
    bold(frame);
  }

  CharSequence boldText(String t) {
    android.text.SpannableString x = new android.text.SpannableString(t);
    x.setSpan(new android.text.style.StyleSpan(1), 0, t.length(), 0);
    return x;
  }

  void bold(View v) {
    if (v instanceof TextView) ((TextView) v).setTypeface(((TextView) v).getTypeface(), 1);
    if (v instanceof android.view.ViewGroup) {
      android.view.ViewGroup g = (android.view.ViewGroup) v;
      for (int i = 0; i < g.getChildCount(); i++) bold(g.getChildAt(i));
    }
  }

  java.io.File bgFile() { return new java.io.File(getFilesDir(), "bg"); }

  void showBg() {
    android.graphics.Bitmap m = bgFile().exists() ? load(bgFile()) : null;
    if (m != null) { bg.setImageBitmap(m); bg.setScaleType(ImageView.ScaleType.CENTER_CROP); bg.setAlpha(0.5f); }
    else { bg.setImageResource(R.drawable.study_time_bg); bg.setScaleType(ImageView.ScaleType.FIT_CENTER); bg.setAlpha(0.35f); }
  }

  android.graphics.Bitmap load(java.io.File f) {
    try {
      if (Build.VERSION.SDK_INT >= 28)
        return android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(f), (dec, info, src) -> {
          int big = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
          dec.setTargetSampleSize(Math.max(1, big / 2000));
        });
      android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
      o.inJustDecodeBounds = true; android.graphics.BitmapFactory.decodeFile(f.getPath(), o);
      o.inSampleSize = Math.max(1, Math.max(o.outWidth, o.outHeight) / 2000); o.inJustDecodeBounds = false;
      return android.graphics.BitmapFactory.decodeFile(f.getPath(), o);
    } catch (Exception e) { return null; }
  }

  void changeBg() {
    new AlertDialog.Builder(this).setItems(new CharSequence[]{boldText("Gallery se photo lagao"), boldText("Purani photo wapas lao")}, (d, i) -> {
      if (i == 0) startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), 1);
      else { bgFile().delete(); showBg(); }
    }).show();
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req != 1 || res != RESULT_OK || data == null || data.getData() == null) return;
    java.io.File tmp = new java.io.File(getFilesDir(), "bg.tmp");
    try (java.io.InputStream in = getContentResolver().openInputStream(data.getData());
         java.io.OutputStream out = new java.io.FileOutputStream(tmp)) {
      byte[] buf = new byte[65536];
      for (int n; (n = in.read(buf)) > 0;) out.write(buf, 0, n);
    } catch (Exception e) { tmp.delete(); }
    if (tmp.exists() && load(tmp) != null && tmp.renameTo(bgFile())) showBg();
    else { tmp.delete(); Toast.makeText(this, "Photo nahi lagi, dusri chuno", Toast.LENGTH_SHORT).show(); }
  }

  void choose() {
    PackageManager pm = getPackageManager();
    String dialer = ((TelecomManager) getSystemService(TELECOM_SERVICE)).getDefaultDialerPackage();
    TreeMap<String, ResolveInfo> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
      String k = r.activityInfo.packageName;
      if (!k.equals(getPackageName()) && !k.equals(dialer) && !k.equals("com.android.settings"))
        map.put(r.loadLabel(pm) + "\u0000" + k, r);
    }
    final List<ResolveInfo> apps = new ArrayList<>(map.values());
    final Set<String> sel = new HashSet<>(p.getStringSet("apps", new HashSet<String>()));
    final int d = (int) getResources().getDisplayMetrics().density;
    final Dialog dlg = new Dialog(this, android.R.style.Theme_DeviceDefault_NoActionBar);
    LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xFF000000);
    TextView title = new TextView(this); title.setText("\u2190  Apps chuno"); title.setTextSize(22); title.setTextColor(0xFFFFFFFF);
    title.setPadding(20 * d, 20 * d, 20 * d, 20 * d); title.setOnClickListener(v -> dlg.dismiss()); root.addView(title);
    ListView list = new ListView(this);
    list.setAdapter(new BaseAdapter() {
      public int getCount() { return apps.size(); }
      public Object getItem(int i) { return apps.get(i); }
      public long getItemId(int i) { return i; }
      public View getView(int i, View old, android.view.ViewGroup parent) {
        ResolveInfo r = apps.get(i); final String k = r.activityInfo.packageName;
        LinearLayout row = new LinearLayout(MainActivity.this); row.setGravity(16); row.setPadding(20 * d, 12 * d, 20 * d, 12 * d);
        ImageView icon = new ImageView(MainActivity.this); icon.setImageDrawable(r.loadIcon(pm)); row.addView(icon, new LinearLayout.LayoutParams(40 * d, 40 * d));
        TextView name = new TextView(MainActivity.this); name.setText(r.loadLabel(pm)); name.setTextSize(17); name.setTextColor(0xFFFFFFFF); name.setPadding(16 * d, 0, 8 * d, 0);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(MainActivity.this); sw.setChecked(sel.contains(k));
        android.content.res.ColorStateList c = new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked}, {}}, new int[]{0xFF0381FE, 0xFF777777});
        sw.setThumbTintList(c); sw.setTrackTintList(c);
        sw.setOnCheckedChangeListener((b, on) -> { if (on) sel.add(k); else sel.remove(k); p.edit().putStringSet("apps", new HashSet<>(sel)).apply(); });
        row.addView(sw); bold(row); return row;
      }
    });
    Switch all = new Switch(this); all.setText("Sab apps"); all.setTextSize(18); all.setTextColor(0xFFFFFFFF); all.setPadding(20 * d, 8 * d, 20 * d, 16 * d);
    all.setOnCheckedChangeListener((b, on) -> {
      sel.clear();
      if (on) for (ResolveInfo r : apps) sel.add(r.activityInfo.packageName);
      p.edit().putStringSet("apps", new HashSet<>(sel)).apply();
      list.invalidateViews();
    });
    root.addView(all);
    root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
    bold(title); bold(all);
    dlg.setContentView(root); dlg.show();
  }

  void begin() {
    String on = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
    for (NumberPicker n : np) n.clearFocus();
    int sec = np[0].getValue() * 3600 + np[1].getValue() * 60 + np[2].getValue();
    String err = on == null || !on.contains(getPackageName()) ? "Pehle permission on karo"
      : p.getStringSet("apps", new HashSet<String>()).isEmpty() ? "Pehle apps chuno"
      : sec < 60 || sec > 86400 ? "1 minute se 24 ghante tak chuno" : null;
    if (err != null) { Toast.makeText(this, boldText(err), Toast.LENGTH_SHORT).show(); return; }
    int total = sec;
    new AlertDialog.Builder(this).setMessage(boldText(String.format(Locale.US, "%02d:%02d:%02d", total / 3600, total / 60 % 60, total % 60) + " tak stop nahi hoga. Blocked app kholne par +5 minute. Settings, Play Store aur uninstall bhi band rahenge. Calls chalu rahenge. Shuru karein?"))
      .setPositiveButton("Haan", (d, w) -> p.edit().putLong("total", total * 1000L).putLong("end", System.currentTimeMillis() + total * 1000L).apply())
      .setNegativeButton("Nahi", null).show();
  }

  @Override public void onResume() { super.onResume(); h.post(tick); }
  @Override public void onPause() { super.onPause(); h.removeCallbacks(tick); }
}
