package com.example.pz_13;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void click(View v) {
        Intent i = new Intent(this, MediaService.class);
        int viewId = v.getId();

        if (viewId == R.id.start) {
            // Запуск сервиса и музыки
            i.putExtra("action", "start");
            startService(i);
        } else if (viewId == R.id.stop) {
            // Остановка сервиса
            stopService(i);
        } else if (viewId == R.id.volume_up) {
            // Увеличение громкости
            i.putExtra("action", "volume_up");
            startService(i);
        } else if (viewId == R.id.volume_down) {
            // Уменьшение громкости
            i.putExtra("action", "volume_down");
            startService(i);
        } else if (viewId == R.id.mute) {
            // Вкл/выкл звука
            i.putExtra("action", "mute");
            startService(i);
        }
    }
}