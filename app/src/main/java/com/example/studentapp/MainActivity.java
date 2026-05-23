package com.example.studentapp;

import android.animation.ObjectAnimator;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import java.io.IOException;
import com.google.gson.Gson;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.File;
import android.widget.EditText;
import android.content.ContentValues;

public class MainActivity extends AppCompatActivity {

    private WebView webView;

    private MediaPlayer mediaPlayer;

    public static final String CHANNEL_ID = "example_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        LinearLayout sectionWebView = findViewById(R.id.sectionWebView);
        LinearLayout sectionMedia = findViewById(R.id.sectionMedia);
        LinearLayout sectionAnimation = findViewById(R.id.sectionAnimation);
        LinearLayout sectionNotification = findViewById(R.id.sectionNotification);
        LinearLayout sectionJson = findViewById(R.id.sectionJson);
        LinearLayout sectionProvider = findViewById(R.id.sectionProvider);

        findViewById(R.id.btnShowWeb).setOnClickListener(v ->
                toggleSection(sectionWebView));

        findViewById(R.id.btnShowMedia).setOnClickListener(v ->
                toggleSection(sectionMedia));

        findViewById(R.id.btnShowAnimation).setOnClickListener(v ->
                toggleSection(sectionAnimation));

        findViewById(R.id.btnShowNotification).setOnClickListener(v ->
                toggleSection(sectionNotification));

        findViewById(R.id.btnShowJson).setOnClickListener(v ->
                toggleSection(sectionJson));

        findViewById(R.id.btnShowProvider).setOnClickListener(v ->
                toggleSection(sectionProvider));

        webView = (WebView) findViewById(R.id.webview);
        webView.setWebViewClient(new WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("https://www.mirea.ru/");

        Button playButton = findViewById(R.id.playButton);
        ImageView discImageView = findViewById(R.id.discImageView);

        ObjectAnimator discRotateAnim = ObjectAnimator.ofFloat(discImageView, "rotation", 0f, 360f);
        discRotateAnim.setDuration(2000);
        discRotateAnim.setRepeatCount(ObjectAnimator.INFINITE);
        discRotateAnim.setRepeatMode(ObjectAnimator.RESTART);

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource("https://dl3s4.muzofond.fm/aHR0cDovL2YubXAzcG9pc2submV0L21wMy8wMDMvMDM0Lzk0Ni8zMDM0OTQ2Lm1wMw==");
            mediaPlayer.prepare();
        } catch (IOException e) {
            e.printStackTrace();
        }

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    discRotateAnim.start();
                } else {
                    mediaPlayer.pause();
                    discRotateAnim.pause();
                }
            }
        });

        final Button fadeButton = findViewById(R.id.fadeButton);
        fadeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator fadeAnim = ObjectAnimator.ofFloat(fadeButton, "alpha", 1f, 0f);
                fadeAnim.setDuration(1000);
                fadeAnim.setRepeatCount(1);
                fadeAnim.setRepeatMode(ObjectAnimator.REVERSE);
                fadeAnim.start();
            }
        });

        TextView scaleText = findViewById(R.id.scaleTextView);
        scaleText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(scaleText, "scaleX", 1f, 2f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(scaleText, "scaleY", 1f, 2f);
                scaleX.setDuration(1000);
                scaleY.setDuration(1000);
                scaleX.start();
                scaleY.start();
            }
        });

        createNotificationChannel();

        final Button notifyButton = findViewById(R.id.notifyButton);
        notifyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationCompat.Builder builder = new NotificationCompat.Builder(MainActivity.this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("База студентов")
                        .setContentText("Данные успешно обновлены!")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT);

                NotificationManager notificationManager = getSystemService(NotificationManager.class);
                notificationManager.notify(1, builder.build());
            }
        });

        final Button delayedNotifyButton = findViewById(R.id.delayedNotifyButton);
        delayedNotifyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scheduleNotification(10000);
            }
        });

        EditText etStudentName = findViewById(R.id.etStudentName);
        EditText etStudentAge = findViewById(R.id.etStudentAge);
        EditText etStudentEmail = findViewById(R.id.etStudentEmail);
        TextView tvJsonResult = findViewById(R.id.tvJsonResult);

        findViewById(R.id.btnSaveJson).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etStudentName.getText().toString();
                int age = Integer.parseInt(etStudentAge.getText().toString());
                String email = etStudentEmail.getText().toString();

                Student student = new Student(name, age, email);

                Gson gson = new Gson();
                String jsonString = gson.toJson(student);

                File file = new File(getFilesDir(), "student.json");
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(jsonString);
                    tvJsonResult.setText("Сохранено в JSON:\n" + jsonString);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        findViewById(R.id.btnLoadJson).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                File file = new File(getFilesDir(), "student.json");
                try (FileReader reader = new FileReader(file)) {
                    Gson gson = new Gson();
                    Student student = gson.fromJson(reader, Student.class);

                    etStudentName.setText(student.name);
                    etStudentAge.setText(String.valueOf(student.age));
                    etStudentEmail.setText(student.email);

                    tvJsonResult.setText("Загружено из JSON:\nИмя: " + student.name
                            + "\nВозраст: " + student.age
                            + "\nEmail: " + student.email);
                } catch (IOException e) {
                    e.printStackTrace();
                    tvJsonResult.setText("Файл не найден. Сначала сохраните данные.");
                }
            }
        });

        TextView tvProviderResult = findViewById(R.id.tvProviderResult);

        findViewById(R.id.btnAddStudent).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ContentValues values = new ContentValues();
                values.put("name", "Иван Иванов");
                values.put("age", 20);
                values.put("email", "ivanov@mirea.ru");

                Uri uri = getContentResolver().insert(StudentProvider.CONTENT_URI, values);

                if (uri != null) {
                    tvProviderResult.setText("Студент добавлен!\nURI: " + uri.toString());
                } else {
                    tvProviderResult.setText("Ошибка добавления");
                }
            }
        });

    }

    private void toggleSection(LinearLayout section) {
        if (section.getVisibility() == View.GONE) {
            section.setVisibility(View.VISIBLE);
        } else {
            section.setVisibility(View.GONE);
        }
    }

    private void scheduleNotification(long delay) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        // Проверка разрешения для Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Если разрешения нет — открываем настройки
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                return;
            }
        }

        Intent notificationIntent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long futureInMillis = System.currentTimeMillis() + delay;
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, futureInMillis, pendingIntent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Example Channel";
            String description = "Channel for example notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}