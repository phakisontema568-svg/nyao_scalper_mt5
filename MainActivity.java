package com.nyao.scalper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView price, signal, details, updated;
    private final String symbol = "BTCUSDT";
    private final int bg = Color.rgb(13,17,23), panel = Color.rgb(25,31,40), muted = Color.rgb(160,170,185);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,24,20,18); root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);
        TextView title = text("NYAO SCALPER", 26, Color.WHITE, true); root.addView(title);
        TextView sub = text("ANDROID SIGNALS • PROTOTYPE", 12, muted, true); sub.setPadding(0,4,0,18); root.addView(sub);
        cardLabel("LIVE MARKET • BINANCE SPOT");
        price = text("Loading BTC/USDT…", 30, Color.WHITE, true); root.addView(price);
        updated = text("Fetching candles", 12, muted, false); updated.setPadding(0,4,0,12); root.addView(updated);
        cardLabel("SIGNAL (EMA TREND DEMO)");
        signal = text("WAIT", 30, Color.rgb(255,190,70), true); root.addView(signal);
        details = text("This initial build uses a simple EMA trend demo. It is not yet the complete Nyao v54 EA strategy.", 14, muted, false); details.setPadding(0,8,0,16); root.addView(details);
        Button refresh = new Button(this); refresh.setText("REFRESH MARKET"); refresh.setOnClickListener(v -> load()); root.addView(refresh);
        TextView warning = text("Educational prototype only. Signals are not guaranteed. No broker connection or live order execution is enabled.", 12, muted, false); warning.setPadding(0,18,0,0); root.addView(warning);
        load();
    }
    private TextView text(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private void cardLabel(String s) { TextView t=text(s,12,muted,true); t.setBackgroundColor(panel); t.setPadding(14,12,14,12); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=8; p.bottomMargin=12; root.addView(t,p); }
    private void load() {
        updated.setText("Updating…");
        new Thread(() -> { try {
            String ticker = get("https://api.binance.com/api/v3/ticker/price?symbol="+symbol);
            org.json.JSONObject obj = new org.json.JSONObject(ticker); double px=obj.getDouble("price");
            String raw = get("https://api.binance.com/api/v3/klines?symbol="+symbol+"&interval=5m&limit=60");
            JSONArray arr = new JSONArray(raw); double[] closes=new double[arr.length()];
            for(int i=0;i<arr.length();i++) closes[i]=arr.getJSONArray(i).getDouble(4);
            double e20=ema(closes,20), e50=ema(closes,50); String dir=e20>e50?"BUY BIAS":e20<e50?"SELL BIAS":"WAIT";
            final String d=dir; final double p=px, a=e20, c=e50;
            runOnUiThread(() -> { price.setText(String.format(Locale.US,"$%,.2f",p)); signal.setText(d); signal.setTextColor(d.startsWith("BUY")?Color.rgb(80,220,150):d.startsWith("SELL")?Color.rgb(255,100,110):Color.rgb(255,190,70)); details.setText(String.format(Locale.US,"5-minute EMA20: %.2f\nEMA50: %.2f\n\nDemo logic only: BUY bias when EMA20 > EMA50; SELL bias when EMA20 < EMA50. Not the original Nyao score or full filters.",a,c)); updated.setText("Live price • refreshed now"); });
        } catch(Exception e) { runOnUiThread(() -> updated.setText("Market data error: check internet and try again.")); } }).start();
    }
    private String get(String u) throws Exception { HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection(); c.setConnectTimeout(10000); c.setReadTimeout(10000); c.setRequestMethod("GET"); BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream())); StringBuilder s=new StringBuilder(); String line; while((line=r.readLine())!=null)s.append(line); r.close(); c.disconnect(); return s.toString(); }
    private double ema(double[] v,int period) { double k=2.0/(period+1), e=v[0]; for(int i=1;i<v.length;i++) e=v[i]*k+e*(1-k); return e; }
}
