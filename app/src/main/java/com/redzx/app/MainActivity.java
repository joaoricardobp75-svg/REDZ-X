package com.redzx.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    EditText editor;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("REDZX", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 24);
        layout.setBackgroundColor(Color.rgb(15, 15, 18));

        TextView title = new TextView(this);
        title.setText("REDZ X");
        title.setTextSize(30);
        title.setTextColor(Color.RED);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("LUA WORKSPACE • ANDROID");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setPadding(0, 5, 0, 25);
        layout.addView(subtitle);

        editor = new EditText(this);
        editor.setGravity(Gravity.TOP);
        editor.setTextColor(Color.WHITE);
        editor.setHint("Escreva seu código Lua aqui...");
        editor.setHintTextColor(Color.GRAY);
        editor.setTextSize(15);
        editor.setPadding(15, 15, 15, 15);
        editor.setBackgroundColor(Color.rgb(35, 35, 40));
        editor.setMinLines(12);
        editor.setSingleLine(false);

        editor.setText(prefs.getString("code", ""));
        layout.addView(editor);

        Button save = new Button(this);
        save.setText("SALVAR CÓDIGO");
        layout.addView(save);

        Button clear = new Button(this);
        clear.setText("LIMPAR EDITOR");
        layout.addView(clear);

        save.setOnClickListener(v -> {
            prefs.edit().putString(
                "code", editor.getText().toString()
            ).apply();

            Toast.makeText(
                this, "Código salvo!", Toast.LENGTH_SHORT
            ).show();
        });

        clear.setOnClickListener(v -> editor.setText(""));

        setContentView(layout);
    }
}