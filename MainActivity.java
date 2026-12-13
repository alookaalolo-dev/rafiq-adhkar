package com.rafiq.adhkar;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, card, actions;
    TextView title, body, counter, hint;
    Button nextBtn, countBtn, pauseBtn, focusBtn;
    ArrayList<Zikr> list = new ArrayList<>();
    int index = 0, remaining = 1;
    String session = "morning";
    boolean paused = false, focusEnabled = false;
    android.content.SharedPreferences prefs;

    static class Zikr {
        String text, note;
        int repeats;
        Zikr(String t, int r, String n) { text=t; repeats=r; note=n; }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("rafiq", MODE_PRIVATE);
        createNotificationChannel();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 41);
        }
        scheduleReminders();
        buildHome();
    }

    int dp(float x) { return (int)(x * getResources().getDisplayMetrics().density); }
    TextView txt(String s, int size, int color) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setGravity(Gravity.CENTER); v.setPadding(dp(10),dp(8),dp(10),dp(8));
        v.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL)); return v;
    }
    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false); return b;
    }
    void base() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(24),dp(20),dp(18)); root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF5F3EA);
        ScrollView scroll = new ScrollView(this); scroll.addView(root);
        setContentView(scroll);
    }
    @Override protected void onStop() {
        super.onStop();
        if (focusEnabled && Build.VERSION.SDK_INT >= 23) {
            NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
            if (nm.isNotificationPolicyAccessGranted()) nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL);
            focusEnabled=false;
        }
    }

    void buildHome() {
        base();
        TextView h = txt("رفيق الأذكار", 29, 0xFF174B3B); h.setTypeface(null,Typeface.BOLD); root.addView(h);
        root.addView(txt("اذكر الله حبًا وطمأنينة",16,0xFF587267));
        LinearLayout morning = new LinearLayout(this); morning.setOrientation(LinearLayout.VERTICAL);
        Button m=button("☀  أذكار الصباح"); Button e=button("☾  أذكار المساء");
        m.setOnClickListener(v -> startSession("morning")); e.setOnClickListener(v -> startSession("evening"));
        root.addView(m, match()); root.addView(e, match());
        Button focus=button("إعداد وضع التركيز والمكالمات"); focus.setOnClickListener(v -> requestFocusPermission()); root.addView(focus, match());
        TextView note=txt("وضع التركيز اختياري ويمكن إيقافه في أي وقت. المكالمات والطوارئ لا يتم حظرها.",14,0xFF52645C);
        root.addView(note);
        Button remind=button("تفعيل تذكيرات الصباح والمساء"); remind.setOnClickListener(v -> { scheduleReminders(); Toast.makeText(this,"تم ضبط التذكيرات اليومية",Toast.LENGTH_SHORT).show(); }); root.addView(remind,match());
        Button settings=button("إيقاف وضع عدم الإزعاج"); settings.setOnClickListener(v -> { if (Build.VERSION.SDK_INT>=23) startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)); }); root.addView(settings,match());
    }
    LinearLayout.LayoutParams match(){ return new LinearLayout.LayoutParams(-1,dp(58)); }

    void loadAzkar(String type) {
        list.clear();
        if (type.equals("morning")) {
            list.add(new Zikr("أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...",1,"من أذكار الصباح"));
            list.add(new Zikr("اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",1,"دعاء الصباح"));
        } else {
            list.add(new Zikr("أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...",1,"من أذكار المساء"));
            list.add(new Zikr("اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",1,"دعاء المساء"));
        }
        list.add(new Zikr("آيَةُ الْكُرْسِيِّ: اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ... (البقرة: 255)",1,"تُقرأ مرة واحدة"));
        list.add(new Zikr("قُلْ هُوَ اللَّهُ أَحَدٌ، اللَّهُ الصَّمَدُ، لَمْ يَلِدْ وَلَمْ يُولَدْ، وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ.",3,"سورة الإخلاص"));
        list.add(new Zikr("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ، مِنْ شَرِّ مَا خَلَقَ... (سورة الفلق كاملة)",3,"سورة الفلق"));
        list.add(new Zikr("قُلْ أَعُوذُ بِرَبِّ النَّاسِ، مَلِكِ النَّاسِ... (سورة الناس كاملة)",3,"سورة الناس"));
        list.add(new Zikr("رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا.",3,""));
        list.add(new Zikr("بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",3,""));
        list.add(new Zikr("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",100,""));
        list.add(new Zikr("اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ.",10,""));
    }
    void startSession(String type) {
        session=type; loadAzkar(type);
        index=prefs.getInt(type+"_index",0); if(index>=list.size()) index=0;
        remaining=prefs.getInt(type+"_remaining",list.get(index).repeats);
        paused=false; buildReader();
    }
    void buildReader() {
        base();
        TextView heading=txt(session.equals("morning")?"أذكار الصباح":"أذكار المساء",25,0xFF174B3B);
        heading.setTypeface(null,Typeface.BOLD); root.addView(heading);
        counter=txt("",15,0xFF668176); root.addView(counter);
        card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
        card.setPadding(dp(20),dp(28),dp(20),dp(28)); card.setBackground(bg(0xFFFFFFFF,22));
        body=txt("",23,0xFF213C32); body.setLineSpacing(dp(9),1f); card.addView(body);
        hint=txt("",14,0xFF74857D); card.addView(hint); root.addView(card,new LinearLayout.LayoutParams(-1,-2));
        countBtn=button("تم التكرار"); countBtn.setOnClickListener(v -> markRepeat()); root.addView(countBtn,match());
        nextBtn=button("التالي"); nextBtn.setOnClickListener(v -> next()); root.addView(nextBtn,match());
        pauseBtn=button("إيقاف مؤقت"); pauseBtn.setOnClickListener(v -> {paused=!paused; pauseBtn.setText(paused?"استكمال":"إيقاف مؤقت"); countBtn.setEnabled(!paused); nextBtn.setEnabled(!paused);}); root.addView(pauseBtn,match());
        Button exit=button("حفظ والخروج"); exit.setOnClickListener(v -> {saveProgress(); buildHome();}); root.addView(exit,match());
        focusBtn=button("تشغيل / إيقاف وضع التركيز"); focusBtn.setOnClickListener(v -> toggleDnd()); root.addView(focusBtn,match());
        render();
    }
    void render() {
        if(list.isEmpty()) return;
        Zikr z=list.get(index);
        counter.setText("الذكر "+(index+1)+" من "+list.size()+"  •  المتبقي من التكرار: "+remaining);
        body.setText(z.text); hint.setText(z.note);
        countBtn.setText(remaining>1?"تمت قراءة الذكر — باقي "+(remaining-1):"تمت قراءة الذكر");
        saveProgress();
    }
    void markRepeat() {
        if(paused) return;
        if(remaining>1) remaining--; else next();
        render();
    }
    void next() {
        if(index<list.size()-1) { index++; remaining=list.get(index).repeats; render(); }
        else { prefs.edit().putInt(session+"_index",0).putInt(session+"_remaining",1).apply();
            new AlertDialog.Builder(this).setTitle("بارك الله فيك 🌿").setMessage("انتهيت من هذه القائمة. تقبّل الله منك.").setPositiveButton("حسنًا",(d,w)->buildHome()).show(); }
    }
    void saveProgress() { prefs.edit().putInt(session+"_index",index).putInt(session+"_remaining",remaining).apply(); }
    void requestFocusPermission() {
        if(Build.VERSION.SDK_INT>=23) {
            NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
            if(!nm.isNotificationPolicyAccessGranted()) {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
                Toast.makeText(this,"اسمح للتطبيق بالوصول إلى وضع عدم الإزعاج من الإعدادات",Toast.LENGTH_LONG).show();
            } else { toggleDnd(); }
        }
    }
    void toggleDnd() {
        if(Build.VERSION.SDK_INT>=23) {
            NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
            if(!nm.isNotificationPolicyAccessGranted()) { requestFocusPermission(); return; }
            focusEnabled=!focusEnabled;
            nm.setInterruptionFilter(focusEnabled?NotificationManager.INTERRUPTION_FILTER_PRIORITY:NotificationManager.INTERRUPTION_FILTER_ALL);
            Toast.makeText(this,focusEnabled?"تم تشغيل وضع التركيز — راجع استثناءات المكالمات في إعدادات الهاتف":"تم إيقاف وضع التركيز",Toast.LENGTH_LONG).show();
        }
    }
    void createNotificationChannel() {
        if(Build.VERSION.SDK_INT>=26) {
            NotificationChannel c=new NotificationChannel("adhkar_reminders","تذكيرات الأذكار",NotificationManager.IMPORTANCE_DEFAULT);
            c.setDescription("تذكير لطيف بأذكار الصباح والمساء");
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }
    void scheduleReminders() {
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
        schedule(am,8,0,1,"حان وقت أذكار الصباح 🌿","ابدأ يومك بذكر الله، ويمكنك القراءة على مهل.");
        schedule(am,18,0,2,"تذكير لطيف بأذكار المساء 🌙","إن تيسر لك، خذ دقائق لذكر الله.");
    }
    void schedule(AlarmManager am,int hour,int minute,int id,String title,String msg) {
        Intent i=new Intent(this,ReminderReceiver.class); i.putExtra("title",title); i.putExtra("msg",msg);
        PendingIntent pi=PendingIntent.getBroadcast(this,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Calendar c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,hour); c.set(Calendar.MINUTE,minute); c.set(Calendar.SECOND,0);
        if(c.getTimeInMillis()<=System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR,1);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
    }
}
