package com.rafiq.adhkar;
import android.content.*; import android.app.*;
public class BootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c, Intent i) {
  if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
   AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
   schedule(c,am,8,1,"حان وقت أذكار الصباح 🌿","ابدأ يومك بذكر الله، ويمكنك القراءة على مهل.");
   schedule(c,am,18,2,"تذكير لطيف بأذكار المساء 🌙","إن تيسر لك، خذ دقائق لذكر الله.");
  }
 }
 void schedule(Context c,AlarmManager am,int hour,int id,String title,String msg) {
  Intent i=new Intent(c,ReminderReceiver.class); i.putExtra("title",title); i.putExtra("msg",msg);
  PendingIntent pi=PendingIntent.getBroadcast(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  java.util.Calendar cal=java.util.Calendar.getInstance(); cal.set(java.util.Calendar.HOUR_OF_DAY,hour); cal.set(java.util.Calendar.MINUTE,0); cal.set(java.util.Calendar.SECOND,0);
  if(cal.getTimeInMillis()<=System.currentTimeMillis()) cal.add(java.util.Calendar.DAY_OF_YEAR,1);
  am.setInexactRepeating(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
 }
}
