package com.example.cricketscoreapp;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID_SCORE = "score_channel";
    public static final String CHANNEL_ID_WICKET = "wicket_channel";
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                // Permission mil gayi hai, ab notification dikha sakte hain.
                // Permission nahi mili. User ko explain kar sakte hain ki kyun zaroori hai.
            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // Permission check for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        // Create notification channels
        createNotificationChannel(CHANNEL_ID_SCORE, "Score Updates", "Notifications for live cricket scores");
        createNotificationChannel(CHANNEL_ID_WICKET, "Wicket Alerts", "Urgent notifications when a wicket falls");

        Button btnSimple = findViewById(R.id.btn_simple_noti);
        btnSimple.setOnClickListener(new View.OnClickListener() {
            @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
            @Override
            public void onClick(View v) {
                showSimpleScoreNotification();
            }
        });
        Button btnBigText = findViewById(R.id.btn_big_text_noti);
        btnBigText.setOnClickListener(new View.OnClickListener() {
            @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
            @Override
            public void onClick(View v) {
                showWicketNotification();
            }
        });
        // onCreate() method ke andar
        Button btnProgress = findViewById(R.id.btn_progress_noti);
        btnProgress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProgressNotification();
            }
        });
    }
    private void createNotificationChannel(String channelId, String channelName, String channelDescription) {
        NotificationChannel channel = new NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(channelDescription);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showBigPictureNotification() {
        // Apni image ko drawable se decode karein
        Bitmap playerImage = BitmapFactory.decodeResource(getResources(), R.drawable.player_image);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID_SCORE)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Century Alert!")
                .setContentText("A fantastic hundred by Virat Kohli!")
                .setStyle(new NotificationCompat.BigPictureStyle()
                        .bigPicture(playerImage)
                        .bigLargeIcon((Bitmap) null) // BigPicture ke saath large icon ko hide karein
                        .setSummaryText("Another milestone reached!"))
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(104, builder.build());
    }
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showSimpleScoreNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID_SCORE)
                .setSmallIcon(R.drawable.ic_notification) // Use a small icon (create one in res/drawable)
                .setContentTitle("Live Score Update")
                .setContentText("IND: 150/2 (20.3 ovs)")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(101, builder.build()); // Unique ID for the notification
    }

    // MainActivity.java ke andar
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showInboxStyleNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID_SCORE)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Cricket Updates")
                .setContentText("You have 3 new updates")
                .setPriority(NotificationCompat.PRIORITY_LOW) // Low priority since it's a summary
                .setStyle(new NotificationCompat.InboxStyle()
                        .addLine("Over 20: 10 runs, no wicket.")
                        .addLine("Over 21: 4 runs, 1 wicket.")
                        .addLine("Over 22: 12 runs, 0 wickets.")
                        .setSummaryText("+3 more updates"));

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(105, builder.build());
    }
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showWicketNotification() {
        String bigText = "Wicket! Virat Kohli is bowled by Adil Rashid. An amazing innings of 99 comes to an end.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID_WICKET)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Wicket Alert!")
                .setContentText("Virat Kohli is out!")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_HIGH); // Use HIGH priority for heads-up notification

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(102, builder.build());
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

    // Add the action button
        builder.addAction(R.drawable.ic_score, "View Scorecard", pendingIntent);
    }

    // MainActivity class ke andar
    private void showProgressNotification() {
        final int notificationId = 103;
        final NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID_SCORE)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Downloading Live Scorecard")
                .setContentText("Download in progress")
                .setPriority(NotificationCompat.PRIORITY_LOW); // Low priority for ongoing background task

        final int maxProgress = 100;
        final Handler handler = new Handler();

        new Thread(new Runnable() {
            int progress = 0;
            @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
            @Override
            public void run() {
                while (progress <= maxProgress) {
                    // Progress update karein
                    builder.setProgress(maxProgress, progress, false);
                    notificationManager.notify(notificationId, builder.build());

                    try {
                        Thread.sleep(500); // 0.5 second ka delay
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    progress += 10;
                }

                // Jab download complete ho jaye, progress bar ko hatayen aur text update karein.
                builder.setContentText("Download complete")
                        .setProgress(0, 0, false); // Progress bar remove karein
                notificationManager.notify(notificationId, builder.build());
            }
        }).start();
    }
}