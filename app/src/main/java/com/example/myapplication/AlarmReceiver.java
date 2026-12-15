package com.example.myapplication;

import static android.content.Intent.getIntent;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.content.ContextCompat;

/**
 * סעיף 15.10 — המקלט ש-AlarmManager מפעיל בזמן שנקבע.
 * תפקידו היחיד: להעיר את TimerService. את BroadcastReceiver נלמד בפרק 16.
 */
public class AlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "AlarmReceiver";
    public static final String KEY_NAME = "name";
    public static final String KEY_JOB = "job";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_WEBSITE = "website";
    public String key;
    public String name;
    public String job;
    public String phone;
    public String website;
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "האזעקה צלצלה — מפעיל את השירות");
        key = intent.getStringExtra("key");
        name  = intent.getStringExtra(KEY_NAME);
        job = intent.getStringExtra(KEY_JOB);
        phone = intent.getStringExtra(KEY_PHONE);
        website = intent.getStringExtra(KEY_WEBSITE);
        Intent svc = new Intent(context, TimerService.class);
        svc.putExtra("key", intent.getStringExtra("key"));
        svc.putExtra("name", intent.getStringExtra("name"));
        svc.putExtra("job", intent.getStringExtra("job"));
        svc.putExtra("phone", intent.getStringExtra("phone"));
        svc.putExtra("website", intent.getStringExtra("website"));
        try {
            ContextCompat.startForegroundService(context, svc);
        } catch (Exception e) {
            // מ-API 31 המערכת חוסמת הפעלת שירות חזית מהרקע במצבים מסוימים
            // (למשל אחרי אזעקה לא מדויקת). תופסים כדי שהאפליקציה לא תקרוס.
            Log.e(TAG, "לא ניתן להפעיל את שירות החזית מהרקע: " + e.getMessage());
        }
    }
}
