package com.example.myapplication;
import static android.content.Intent.getIntent;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Locale;
import java.util.Random;

/**
 * סעיף 15.9 — שירות חזית מלא: טיימר שסופר שניות ומעדכן את ההתראה שלו.
 * ההתראה כוללת כפתור "עצור" שמחזיר Intent עם ACTION_STOP לשירות עצמו.
 */
public class TimerService extends Service {

    public  static final String CHANNEL_ID  = "timer_channel";
    public  static final String ACTION_STOP = "com.example.myapplication.STOP";
    private static final String TAG         = "TimerService";

    private volatile boolean running = false;
    public Random random = new Random();
    public int RequestCode;
    int NOTIF_ID = random.nextInt(100);
    public static final String KEY_NAME = "name";
    public static final String KEY_JOB = "job";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_WEBSITE = "website";
    public String name;
    public String job;
    public String phone;
    public String website;
    private NotificationManagerCompat nm;
    @Override
    public IBinder onBind(Intent intent) {
        return null;                                   // שירות started בלבד
    }

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d(TAG, "onCreate");
        nm = NotificationManagerCompat.from(this);
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand  startId=" + startId
                + "  thread=" + Thread.currentThread().getName());

        // בקשת עצירה שהגיעה מכפתור ההתראה
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        // כבר רץ? לא פותחים תהליכון שני
        if (running) {
            return START_STICKY;
        }

        running = true;

        assert intent != null;
        name  = intent.getStringExtra(KEY_NAME);
        job = intent.getStringExtra(KEY_JOB);
        phone = intent.getStringExtra(KEY_PHONE);
        website = intent.getStringExtra(KEY_WEBSITE);
        Card c = new Card(name, job, phone, website);
        // חייבים לקרוא לזה תוך 5 שניות מ-startForegroundService
        startForeground(NOTIF_ID, buildNotification(c).build());

        new Thread(new Runnable() {
            @Override
            public void run() {

                while (running) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        return;
                    }

                    // מעדכנים את אותה התראה — אותו NOTIF_ID
                    assert intent != null;
                    name  = intent.getStringExtra(KEY_NAME);
                    job = intent.getStringExtra(KEY_JOB);
                    phone = intent.getStringExtra(KEY_PHONE);
                    website = intent.getStringExtra(KEY_WEBSITE);
                    Card c = new Card(name, job, phone, website);
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                            || ContextCompat.checkSelfPermission(getBaseContext(), Manifest.permission.POST_NOTIFICATIONS)
                            == PackageManager.PERMISSION_GRANTED) {

                        nm.notify(NOTIF_ID, buildNotification(c).build());
                    }

                }
            }
        }).start();

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        running = false;                               // מסמן לתהליכון לעצור
        stopForeground(true);                          // מסיר את ההתראה
//        Log.d(TAG, "onDestroy — נעצר על " + format(seconds));
    }

    /** בונה את ההתראה עם הזמן הנוכחי ועם כפתור עצירה */
    private NotificationCompat.Builder buildNotification(Card c) {
        int RequestCode = random.nextInt(100);
        NOTIF_ID = random.nextInt(100);
        Intent intent = new Intent(this, CardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // ② PendingIntent — הרשאה למערכת להפעיל את ה-Intent הזה בשמנו

        PendingIntent pi = PendingIntent.getActivity(

                this,                       // הקשר

                RequestCode,                          // requestCode — מבדיל בין PendingIntent-ים
                intent,                     // ה-Intent שיופעל
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_email)   // חובה!
                        .setContentTitle(getString(R.string.success_firebase))
                        .setContentText(c.getName() +" "+ getString(R.string.card_s))
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText("זו התראה מלאה. לחיצה עליה מפעילה PendingIntent "
                                        + "שפותח את DetailsActivity ומעביר אליו נתונים."))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)   // לתאימות לפני API 26
                        .setContentIntent(pi)
                        .setAutoCancel(true);      // ההתראה נעלמת אחרי הלחיצה
    }

    private void createChannel() {
        // ערוצים קיימים רק מאנדרואיד 8. במכשיר ישן יותר אין מה ליצור
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,                                 // מזהה פנימי

                    getString(R.string.about_title),                             // השם שהמשתמש רואה בהגדרות
                    NotificationManager.IMPORTANCE_DEFAULT);     // רמת חשיבות

            channel.setDescription("התראות של אפליקציית ההדגמה");

            nm.createNotificationChannel(channel);   // יצירה חוזרת אינה מזיקה
        }
    }
}
