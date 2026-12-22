package com.you.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_FILE = 41;
    private final int bg = Color.rgb(7, 7, 15), panel = Color.rgb(23, 21, 35), purple = Color.rgb(153, 45, 255);
    private TextView display, subtitle;
    private String expression = "";
    private final List<String> savedItems = new ArrayList<>();
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        showCalculator();
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if (stroke > 0) d.setStroke(1, stroke); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private void base(String title) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20, 18, 20, 16);
        root.setBackgroundColor(bg); setContentView(root);
        TextView bar = text("☰     " + title + "                                      ⋮", 18, Color.WHITE, true);
        bar.setPadding(0, 8, 0, 22); root.addView(bar);
    }
    private void showCalculator() {
        base("YOU Calculator");
        TextView brand = text("YOU  /  CALCULATOR", 12, 0xffa96aff, true); root.addView(brand);
        display = text(expression.isEmpty() ? "0" : expression, 42, Color.WHITE, false);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL); display.setMinHeight(170);
        root.addView(display, new LinearLayout.LayoutParams(-1, 0, 1));
        subtitle = text("Standard calculator", 12, 0xff888397, false); subtitle.setGravity(Gravity.RIGHT); root.addView(subtitle);
        String[][] keys = {{"AC","( )","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"0",".","⌫","="}};
        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this); line.setOrientation(LinearLayout.HORIZONTAL);
            for (String k : row) {
                TextView b = text(k, 23, Color.WHITE, true); b.setGravity(Gravity.CENTER);
                b.setBackground(shape((k.equals("=") || "÷×−+".contains(k) && k.length()==1) ? purple : panel, 22, 0xff393044));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 62, 1); p.setMargins(4, 5, 4, 5);
                line.addView(b, p); b.setOnClickListener(v -> press(k));
            }
            root.addView(line);
        }
        TextView hint = text("Enter your secret PIN and press = to open your locker", 11, 0xff777184, false);
        hint.setGravity(Gravity.CENTER); hint.setPadding(0, 12, 0, 0); root.addView(hint);
    }
    private void press(String k) {
        if (k.equals("AC")) expression = "";
        else if (k.equals("⌫")) { if (!expression.isEmpty()) expression = expression.substring(0, expression.length()-1); }
        else if (k.equals("=")) {
            if (expression.equals("2580")) { expression = ""; showLocker(); return; }
            try { String result = evaluate(expression); expression = result; }
            catch (Exception e) { expression = "Error"; }
        } else if (k.equals("( )")) expression += expression.endsWith(")") ? "(" : ")";
        else expression += k;
        display.setText(expression.isEmpty() ? "0" : expression);
    }
    private String evaluate(String s) {
        String x = s.replace("×","*").replace("÷","/").replace("−","-").replace("%","/100");
        // A compact precedence-aware evaluator for basic arithmetic.
        class Parser {
            int i=0;
            double expr(){ double v=term(); while(i<x.length()){ char c=x.charAt(i); if(c=='+'||c=='-'){i++; double n=term(); v=c=='+'?v+n:v-n;} else break;} return v; }
            double term(){ double v=factor(); while(i<x.length()){char c=x.charAt(i); if(c=='*'||c=='/'){i++; double n=factor(); v=c=='*'?v*n:v/n;} else break;} return v;}
            double factor(){ while(i<x.length()&&x.charAt(i)==' ')i++; if(i<x.length()&&x.charAt(i)=='('){i++;double v=expr();if(i<x.length()&&x.charAt(i)==')')i++;return v;} int st=i; if(i<x.length()&&(x.charAt(i)=='-'||x.charAt(i)=='+'))i++; while(i<x.length()&&(Character.isDigit(x.charAt(i))||x.charAt(i)=='.'))i++; if(st==i)throw new RuntimeException(); return Double.parseDouble(x.substring(st,i)); }
        }
        Parser p = new Parser(); double v=p.expr(); if (p.i != x.length() || !Double.isFinite(v)) throw new RuntimeException();
        return v == (long)v ? String.valueOf((long)v) : String.valueOf(v);
    }
    private void showLocker() {
        base("My Locker");
        TextView lock = text("▣", 42, purple, true); lock.setGravity(Gravity.CENTER); root.addView(lock);
        TextView heading = text("Your Private Space", 25, Color.WHITE, true); heading.setGravity(Gravity.CENTER); root.addView(heading);
        TextView sub = text("Private vault • On this device", 13, 0xffaaa4b5, false); sub.setGravity(Gravity.CENTER); sub.setPadding(0,5,0,20); root.addView(sub);
        String[][] cards = {{"▧","Photos"},{"▶","Videos"},{"▤","Documents"},{"♫","Audio"},{"☷","Private Notes"},{"✦","Passwords"}};
        for (int i=0;i<cards.length;i+=2) {
            LinearLayout row = new LinearLayout(this);
            for(int j=i;j<Math.min(i+2,cards.length);j++) {
                final String category=cards[j][1];
                LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(14,14,10,14); card.setBackground(shape(panel,20,0xff49305e));
                TextView icon=text(cards[j][0],25,purple,true); card.addView(icon);
                TextView name=text(category,15,Color.WHITE,true); name.setPadding(0,7,0,0); card.addView(name);
                TextView count=text(category.equals("Private Notes")||category.equals("Passwords")?"Open":"Browse files",11,0xffaaa4b5,false); card.addView(count);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,105,1); lp.setMargins(4,5,4,5); row.addView(card,lp);
                card.setOnClickListener(v -> { if(category.equals("Private Notes")) showNotes(); else if(category.equals("Passwords")) showPasswords(); else pickFile(category); });
            }
            root.addView(row);
        }
        TextView add = text("+  Add files to vault", 17, Color.WHITE, true); add.setGravity(Gravity.CENTER); add.setBackground(shape(purple,24,0)); add.setPadding(12,16,12,16);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,58); ap.setMargins(4,18,4,8); root.addView(add,ap); add.setOnClickListener(v -> pickFile("Files"));
        TextView back=text("←  Back to calculator",14,0xffb98aff,true); back.setGravity(Gravity.CENTER); back.setPadding(0,14,0,0); root.addView(back); back.setOnClickListener(v -> showCalculator());
        TextView note=text("Demo vault: selected file names are shown in this session. Encryption and persistent file storage are not yet implemented.",10,0xff81798e,false); note.setPadding(4,16,4,0); root.addView(note);
    }
    private void pickFile(String type) {
        Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT); in.setType("*/*"); in.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(in,PICK_FILE); } catch(Exception e) { Toast.makeText(this,"File picker unavailable",Toast.LENGTH_SHORT).show(); }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_FILE && resultCode==RESULT_OK && data!=null && data.getData()!=null) {
            Uri uri=data.getData(); getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            savedItems.add(uri.toString());
            Toast.makeText(this,"File selected. Secure storage will be added in the next build.",Toast.LENGTH_LONG).show();
        }
    }
    private void showNotes() {
        base("Private Notes"); EditText e=new EditText(this); e.setHint("Write a private note..."); e.setTextColor(Color.WHITE); e.setHintTextColor(0xff888397); e.setMinLines(6); e.setGravity(Gravity.TOP); e.setBackground(shape(panel,18,0xff49305e)); root.addView(e,new LinearLayout.LayoutParams(-1,180));
        TextView info=text("Notes are a UI preview and are not saved yet.",12,0xffaaa4b5,false); info.setPadding(0,12,0,12); root.addView(info);
        TextView back=text("← Back to locker",16,purple,true); root.addView(back); back.setOnClickListener(v->showLocker());
    }
    private void showPasswords() {
        base("Password Manager"); TextView info=text("Password manager preview",18,Color.WHITE,true); root.addView(info);
        TextView warning=text("Secure password encryption and saving will be added before this feature is used for real credentials. Do not enter actual passwords here yet.",14,0xffaaa4b5,false); warning.setPadding(0,18,0,18); root.addView(warning);
        TextView back=text("← Back to locker",16,purple,true); root.addView(back); back.setOnClickListener(v->showLocker());
    }
}