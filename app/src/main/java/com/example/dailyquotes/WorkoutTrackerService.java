package com.example.dailyquotes;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import androidx.core.app.NotificationCompat;

public class WorkoutTrackerService extends Service {

    private static final String CHANNEL_ID = "workout_tracker_channel";
    private static final String TAG = "WorkoutTracker";
    private static final int NOTIFICATION_ID = 1001;

    private Handler handler;
    private Runnable runnable;
    private boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!isRunning) {
            isRunning = true;
            startForeground(NOTIFICATION_ID, buildNotification());
            startTracking();
            Log.d(TAG, "✅ Workout Tracker Service Started");
        }
        return START_STICKY;
    }

    private void startTracking() {
        runnable = () -> {
            if (isRunning) {
                Log.d(TAG, "📍 Workout data polled - " + System.currentTimeMillis());
                handler.postDelayed(runnable, 5000); // every 5 seconds
            }
        };
        handler.post(runnable);
    }

    private Notification buildNotification() {
        Intent stopIntent = new Intent(this, WorkoutTrackerService.class);
        stopIntent.setAction("STOP");

        PendingIntent stopPendingIntent = PendingIntent.getService(
                this, 0, stopIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Workout Tracker Active")
                .setContentText("Tracking workout duration...")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .addAction(android.R.drawable.ic_delete, "Stop Tracking", stopPendingIntent)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Workout Tracking Channel",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Shows when workout tracking is running");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
        Log.d(TAG, "❌ Workout Tracker Service Stopped");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}