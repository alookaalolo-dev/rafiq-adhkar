package com.rafiq.adhkar;
import android.app.*; import android.content.*; import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context context, Intent intent) {
  String title=intent.getStringExtra("title"), msg=intent.getStringExtra("msg");
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(context,"adhkar_reminders"):new Notification.Builder(context);
  b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title==null?"رفيق الأذكار":title).setContentText(msg==null?"يمكنك إكمال وردك متى تيسر لك.":msg).setAutoCancel(true);
  ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).notify(title!=null&&title.contains("المساء")?2:1,b.build());
 }
}
