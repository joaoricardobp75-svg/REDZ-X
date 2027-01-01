
package com.redzx.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import org.json.JSONObject;
import java.util.Iterator;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class MainActivity extends Activity {

    LinearLayout root, content, nav;
    EditText editor;
    SharedPreferences prefs;

    final int BG = Color.rgb(8, 10, 10);
    final int PANEL = Color.rgb(18, 23, 21);
    final int GREEN = Color.rgb(57, 255, 120);
    final int WHITE = Color.WHITE;
    final int GRAY = Color.LTGRAY;

    static final int IMPORT_LUA = 101;
    static final int EXPORT_LUA = 102;

    String currentScreen = "HOME";
    String pendingExport = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("REDZX", MODE_PRIVATE);
        showScreen("HOME");
    }

    GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(18);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(GREEN);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setBackground(shape(PANEL, GREEN));
        return b;
    }

    void showScreen(String screen) {
        currentScreen = screen;

        root = vertical();
        root.setPadding(18, 25, 18, 12);
        root.setBackgroundColor(BG);

        TextView title = text("REDZ X", 29, GREEN);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        root.addView(text("LUA WORKSPACE • ANDROID", 11, GRAY));

        TextView line = text("━━━━━━━━━━━━━━━━━━━━━━━━", 13, GREEN);
        line.setPadding(0, 12, 0, 12);
        root.addView(line);

        content = vertical();
        root.addView(content,
            new LinearLayout.LayoutParams(-1, 0, 1));

        nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(shape(PANEL, GREEN));

        addNav("HOME");
        addNav("EDITOR");
        addNav("SCRIPTS");
        addNav("SETTINGS");

        root.addView(nav,
            new LinearLayout.LayoutParams(-1, 55));

        setContentView(root);

        if (screen.equals("HOME")) home();
        if (screen.equals("EDITOR")) editorScreen();
        if (screen.equals("SCRIPTS")) scriptsScreen();
        if (screen.equals("SETTINGS")) settingsScreen();
    }

    void addNav(String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextSize(10);
        b.setAllCaps(false);
        b.setTextColor(
            currentScreen.equals(name) ? GREEN : WHITE
        );
        b.setBackgroundColor(Color.TRANSPARENT);

        nav.addView(b,
            new LinearLayout.LayoutParams(0, -1, 1));

        b.setOnClickListener(v -> showScreen(name));
    }

    void home() {
        TextView heading = text("PAINEL PRINCIPAL", 20, WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        content.addView(text(
            "\nBem-vindo ao REDZ X.\n\n" +
            "Seu espaço para organizar e editar códigos Lua.\n",
            15, GRAY));

        addPanel("EDITOR LUA",
            "Escreva e salve seus códigos.",
            "ABRIR EDITOR", "EDITOR");

        addPanel("BIBLIOTECA",
            "Organize seus scripts salvos.",
            "VER SCRIPTS", "SCRIPTS");

        content.addView(text(
            "\nSTATUS: ATIVO\nTEMA: GREEN NEON\nVERSÃO: 3.0",
            12, GREEN));
    }

    void addPanel(String heading, String description,
                  String action, String destination) {
        LinearLayout p = vertical();
        p.setPadding(15, 15, 15, 15);
        p.setBackground(shape(PANEL, GREEN));

        TextView h = text(heading, 17, GREEN);
        h.setTypeface(null, Typeface.BOLD);
        p.addView(h);

        TextView d = text(description, 13, GRAY);
        d.setPadding(0, 8, 0, 10);
        p.addView(d);

        Button b = button(action);
        p.addView(b);
        b.setOnClickListener(v -> showScreen(destination));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 10, 0, 5);
        content.addView(p, params);
    }

    void editorScreen() {
        TextView heading = text("EDITOR LUA", 20, GREEN);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        content.addView(text(
            "Escreva, importe ou edite seu código.",
            13, GRAY));

        editor = new EditText(this);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setTextColor(WHITE);
        editor.setHint("Digite seu código Lua aqui...");
        editor.setHintTextColor(GRAY);
        editor.setTextSize(14);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setPadding(14, 14, 14, 14);
        editor.setBackground(shape(PANEL, GREEN));
        editor.setMinLines(5);
        editor.setSingleLine(false);
        editor.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );

        editor.setText(prefs.getString("code", ""));

        content.addView(editor,
            new LinearLayout.LayoutParams(-1, 0, 1));

        Button save = button("SALVAR RASCUNHO");
        Button clear = button("LIMPAR EDITOR");
        Button library = button("SALVAR NA BIBLIOTECA");
        Button importFile = button("IMPORTAR ARQUIVO .LUA");
        Button exportFile = button("EXPORTAR ARQUIVO .LUA");

        content.addView(save);
        content.addView(clear);
        content.addView(library);
        content.addView(importFile);
        content.addView(exportFile);

        save.setOnClickListener(v -> {
            saveDraft();
            Toast.makeText(this, "Rascunho salvo!",
                Toast.LENGTH_SHORT).show();
        });

        clear.setOnClickListener(v -> editor.setText(""));

        library.setOnClickListener(v -> saveScript());

        importFile.setOnClickListener(v -> importLua());

        exportFile.setOnClickListener(v -> exportLua());
    }

    void saveDraft() {
        if (editor != null) {
            prefs.edit().putString(
                "code", editor.getText().toString()
            ).apply();
        }
    }

    void importLua() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, IMPORT_LUA);
    }

    void exportLua() {
        if (editor == null) return;

        pendingExport = editor.getText().toString();

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "meu_script.lua");

        startActivityForResult(intent, EXPORT_LUA);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        try {
            if (requestCode == IMPORT_LUA) {
                InputStream input = getContentResolver()
                    .openInputStream(uri);

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, "UTF-8"));

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line).append("\n");
                }

                reader.close();

                String code = result.toString();

                prefs.edit().putString("code", code).apply();

                showScreen("EDITOR");
                editor.setText(code);

                Toast.makeText(this, "Arquivo importado!",
                    Toast.LENGTH_SHORT).show();
            }

            if (requestCode == EXPORT_LUA) {
                OutputStream output =
                    getContentResolver().openOutputStream(uri);

                OutputStreamWriter writer =
                    new OutputStreamWriter(output, "UTF-8");

                writer.write(pendingExport);
                writer.close();

                Toast.makeText(this, "Arquivo exportado!",
                    Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this,
                "Erro ao acessar o arquivo.",
                Toast.LENGTH_LONG).show();
        }
    }

    void saveScript() {
        EditText name = new EditText(this);
        name.setHint("Nome do script");

        new android.app.AlertDialog.Builder(this)
            .setTitle("Salvar script")
            .setView(name)
            .setPositiveButton("SALVAR", (dialog, which) -> {
                String scriptName =
                    name.getText().toString().trim();

                if (scriptName.isEmpty()) {
                    Toast.makeText(this, "Digite um nome.",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    JSONObject scripts = new JSONObject(
                        prefs.getString("scripts", "{}"));

                    scripts.put(scriptName,
                        editor.getText().toString());

                    prefs.edit().putString(
                        "scripts", scripts.toString()
                    ).apply();

                    Toast.makeText(this,
                        "Script salvo na biblioteca!",
                        Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(this, "Erro ao salvar.",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void scriptsScreen() {
        TextView heading = text("MINHA BIBLIOTECA", 20, GREEN);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        content.addView(text(
            "Toque em um script para abrir no editor.",
            13, GRAY));

        try {
            JSONObject scripts = new JSONObject(
                prefs.getString("scripts", "{}"));

            Iterator<String> keys = scripts.keys();

            if (!keys.hasNext()) {
                content.addView(text(
                    "\nNenhum script salvo ainda.",
                    14, GRAY));
            }

            while (keys.hasNext()) {
                String name = keys.next();

                Button item = button("▸ " + name);
                content.addView(item);

                item.setOnClickListener(v -> {
                    try {
                        String code = scripts.getString(name);

                        prefs.edit().putString(
                            "code", code
                        ).apply();

                        showScreen("EDITOR");
                        editor.setText(code);

                    } catch (Exception e) {
                        Toast.makeText(this, "Erro ao abrir.",
                            Toast.LENGTH_SHORT).show();
                    }
                });

                Button delete = button("EXCLUIR " + name);
                content.addView(delete);

                delete.setOnClickListener(v -> {
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("Excluir script?")
                        .setMessage(name)
                        .setPositiveButton("EXCLUIR",
                            (dialog, which) -> {
                                scripts.remove(name);
                                prefs.edit().putString(
                                    "scripts", scripts.toString()
                                ).apply();
                                showScreen("SCRIPTS");
                            })
                        .setNegativeButton("CANCELAR", null)
                        .show();
                });
            }

        } catch (Exception e) {
            content.addView(text(
                "Erro ao carregar biblioteca.",
                13, GRAY));
        }
    }

    void settingsScreen() {
        TextView heading = text("CONFIGURAÇÕES", 20, GREEN);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        content.addView(text(
            "\nREDZ X • VERSÃO 3.0\n\n" +
            "Tema: Preto + Verde Neon\n" +
            "Editor: Lua\n" +
            "Armazenamento: Local\n" +
            "Importação: Arquivos Lua\n" +
            "Exportação: Arquivos Lua\n\n" +
            "O aplicativo organiza e edita códigos Lua. " +
            "Não injeta códigos no Roblox nem executa scripts dentro do jogo.",
            14, GRAY));

        Button clear = button("APAGAR TODOS OS SCRIPTS");
        content.addView(clear);

        clear.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Apagar biblioteca?")
                .setMessage("Todos os scripts serão excluídos.")
                .setPositiveButton("APAGAR", (dialog, which) -> {
                    prefs.edit().remove("scripts").apply();
                    Toast.makeText(this, "Biblioteca apagada.",
                        Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("CANCELAR", null)
                .show();
        });
    }
}
