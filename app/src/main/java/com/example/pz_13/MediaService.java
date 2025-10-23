package com.example.pz_13;

import android.app.Service;
import android.content.Intent;
import android.content.res.Resources;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.widget.Toast;
import android.content.res.AssetFileDescriptor;
import java.io.IOException;

public class MediaService extends Service {
    MediaPlayer ambientMediaPlayer;
    private float currentVolume = 1.0f;

    @Override
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Toast.makeText(this, "Сервис создан", Toast.LENGTH_SHORT).show();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("action")) {
            String action = intent.getStringExtra("action");
            handleAction(action);
        } else {
            // Запуск музыки по умолчанию
            startMusic();
        }
        return START_STICKY;
    }

    private void handleAction(String action) {
        if (action.equals("start")) {
            startMusic();
        } else if (action.equals("pause")) {
            pauseMusic();
        } else if (action.equals("volume_up")) {
            increaseVolume();
        } else if (action.equals("volume_down")) {
            decreaseVolume();
        } else if (action.equals("mute")) {
            toggleMute();
        }
    }

    private void startMusic() {
        try {
            if (ambientMediaPlayer == null) {
                // Создаем MediaPlayer
                ambientMediaPlayer = new MediaPlayer();

                // Пробуем загрузить из raw ресурсов
                try {
                    AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.music);
                    ambientMediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                    afd.close();
                } catch (Resources.NotFoundException e) {
                    // Если файл в raw не найден, используем системный звук
                    ambientMediaPlayer.setDataSource(this, android.provider.Settings.System.DEFAULT_RINGTONE_URI);
                    Toast.makeText(this, "Используется системный звук", Toast.LENGTH_SHORT).show();
                }

                ambientMediaPlayer.setLooping(true);
                ambientMediaPlayer.prepare(); // Синхронная подготовка
                ambientMediaPlayer.setVolume(currentVolume, currentVolume);
            }

            if (!ambientMediaPlayer.isPlaying()) {
                ambientMediaPlayer.start();
                Toast.makeText(this, "Музыка запущена", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Ошибка загрузки музыки: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void pauseMusic() {
        if (ambientMediaPlayer != null && ambientMediaPlayer.isPlaying()) {
            ambientMediaPlayer.pause();
            Toast.makeText(this, "Музыка приостановлена", Toast.LENGTH_SHORT).show();
        }
    }

    private void increaseVolume() {
        if (currentVolume < 1.0f) {
            currentVolume += 0.1f;
            if (currentVolume > 1.0f) currentVolume = 1.0f;
            if (ambientMediaPlayer != null) {
                ambientMediaPlayer.setVolume(currentVolume, currentVolume);
            }
            Toast.makeText(this, "Громкость: " + (int)(currentVolume * 100) + "%", Toast.LENGTH_SHORT).show();
        }
    }

    private void decreaseVolume() {
        if (currentVolume > 0.0f) {
            currentVolume -= 0.1f;
            if (currentVolume < 0.0f) currentVolume = 0.0f;
            if (ambientMediaPlayer != null) {
                ambientMediaPlayer.setVolume(currentVolume, currentVolume);
            }
            Toast.makeText(this, "Громкость: " + (int)(currentVolume * 100) + "%", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleMute() {
        if (currentVolume > 0.0f) {
            currentVolume = 0.0f;
            if (ambientMediaPlayer != null) {
                ambientMediaPlayer.setVolume(0.0f, 0.0f);
            }
            Toast.makeText(this, "Звук выключен", Toast.LENGTH_SHORT).show();
        } else {
            currentVolume = 0.5f;
            if (ambientMediaPlayer != null) {
                ambientMediaPlayer.setVolume(0.5f, 0.5f);
            }
            Toast.makeText(this, "Звук включен", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        if (ambientMediaPlayer != null) {
            if (ambientMediaPlayer.isPlaying()) {
                ambientMediaPlayer.stop();
            }
            ambientMediaPlayer.release();
            ambientMediaPlayer = null;
        }
        Toast.makeText(this, "Сервис остановлен", Toast.LENGTH_SHORT).show();
        super.onDestroy();
    }
}
