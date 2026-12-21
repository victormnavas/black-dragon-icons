package com.victor.blackdragonicons;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.rgb(12, 12, 16));

        TextView title = new TextView(this);
        title.setText("BLACK DRAGON");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("ICON PACK");
        subtitle.setTextColor(Color.rgb(190, 35, 35));
        subtitle.setTextSize(18);
        subtitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 24);

        TextView info = new TextView(this);
        info.setText("Paquete de iconos instalado.\n\nPara aplicarlo, abre la configuración de temas de tu launcher y selecciona Black Dragon Icons.\n\nCompatible con launchers que admiten paquetes de iconos Android.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        info.setLineSpacing(4, 1.1f);

        root.addView(title);
        root.addView(subtitle);
        root.addView(info);
        setContentView(root);
    }
}