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
        if (intent == null) { stopSelf(); return START_NOT_STICKY; }

        String key = intent.getStringExtra("key");
        Card c = new Card(
                intent.getStringExtra(KEY_NAME),
                intent.getStringExtra(KEY_JOB),
                intent.getStringExtra(KEY_PHONE),
                intent.getStringExtra(KEY_WEBSITE));
        c.setKey(key);

        int notifId = key != null ? key.hashCode() : startId;

        // required within 5 seconds of startForegroundService
        startForeground(notifId, buildNotification(c, notifId).build());

        // keep the notification, release the service
        stopForeground(Service.STOP_FOREGROUND_DETACH);
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    private NotificationCompat.Builder buildNotification(Card c, int notifId) {
        Intent intent = new Intent(this, CardActivity.class);
        intent.putExtra("key", c.getKey());
        intent.putExtra("name", c.getName());
        intent.putExtra("job", c.getJob());
        intent.putExtra("phone", c.getPhone());
        intent.putExtra("website", c.getSite());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pi = PendingIntent.getActivity(this, notifId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle(getString(R.string.success_firebase))
                .setContentText(c.getName() + " " + getString(R.string.card_s))
                .setContentIntent(pi)
                .setAutoCancel(true);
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
