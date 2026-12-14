package com.example.myapplication;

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

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "האזעקה צלצלה — מפעיל את השירות");

        Intent svc = new Intent(context, TimerService.class);
        try {
            ContextCompat.startForegroundService(context, svc);
        } catch (Exception e) {
            // מ-API 31 המערכת חוסמת הפעלת שירות חזית מהרקע במצבים מסוימים
            // (למשל אחרי אזעקה לא מדויקת). תופסים כדי שהאפליקציה לא תקרוס.
            Log.e(TAG, "לא ניתן להפעיל את שירות החזית מהרקע: " + e.getMessage());
        }
    }
}
