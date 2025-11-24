package com.carlos.frutipro;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

/**
 * Actividad principal: controla un relé mediante MQTT o comandos de voz.
 */
public class MainPrincipal extends AppCompatActivity {

    private static final String TAG = "MainPrincipal";

    // UI
    private Button botonEncender, botonApagar, botonVoz;

    // MQTT
    private MqttManager mqttManager;
    private static final String TOPICO_CONTROL = "ESP8266/Rele/Control";
    private static final String TOPICO_ESTADO = "ESP8266/Rele/Estado";

    // Reconocimiento de voz
    private static final int PERMISO_MICROFONO = 1;
    private static final int CODIGO_VOZ = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_principal);

        inicializarVistas();
        solicitarPermisoMicrofono();
        inicializarConexionMQTT();
        configurarEventosBotones();
    }

    /* =====================================================
       CONFIGURAR VISTAS
       ===================================================== */
    private void inicializarVistas() {
        botonEncender = findViewById(R.id.buttonEncender);
        botonApagar = findViewById(R.id.buttonApagar);
        botonVoz = findViewById(R.id.buttonVoz);
    }

    /* =====================================================
       CONEXIÓN MQTT
       ===================================================== */
    private void inicializarConexionMQTT() {

        mqttManager = new MqttManager(this, (topic, mensaje) -> {

            Log.d(TAG, "Mensaje recibido [" + topic + "]: " + mensaje);

            // Procesamos el mensaje recibido desde el relé
            runOnUiThread(() -> {
                String texto = mensaje.toLowerCase();

                if (texto.contains("encendida")) {
                    Toast.makeText(this, "El sistema de riego está encendida", Toast.LENGTH_SHORT).show();
                } else if (texto.contains("apagada")) {
                    Toast.makeText(this, "El sistema de riego está apagada", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Suscripción leve con espera
        new Handler().postDelayed(
                () -> mqttManager.suscribirse(TOPICO_ESTADO),
                1500
        );
    }

    /* =====================================================
       BOTONES
       ===================================================== */
    private void configurarEventosBotones() {

        botonEncender.setOnClickListener(v -> {
            enviarMQTTConReintento(TOPICO_CONTROL, "ON");
        });

        botonApagar.setOnClickListener(v -> {
            enviarMQTTConReintento(TOPICO_CONTROL, "OFF");
        });

        botonVoz.setOnClickListener(v -> iniciarReconocimientoDeVoz());
    }

    /* =====================================================
       ENVIAR COMANDO CON REINTENTO
       ===================================================== */
    private void enviarMQTTConReintento(String topic, String mensaje) {

        if (mqttManager == null) {
            Toast.makeText(this, "MQTT no inicializado", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            mqttManager.publicar(topic, mensaje);
            Log.d(TAG, "Publicado: " + mensaje);

        } catch (Exception e) {
            Log.e(TAG, "Error al publicar, reintentando...");

            new Handler().postDelayed(
                    () -> mqttManager.publicar(topic, mensaje),
                    1000
            );
        }
    }

    /* =====================================================
       PERMISOS
       ===================================================== */
    private void solicitarPermisoMicrofono() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISO_MICROFONO
            );
        }
    }

    /* =====================================================
       RECONOCIMIENTO DE VOZ
       ===================================================== */
    private void iniciarReconocimientoDeVoz() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this, "Debe otorgar permiso de micrófono", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga 'encender' o 'apagar'");

        try {
            startActivityForResult(intent, CODIGO_VOZ);

        } catch (Exception e) {
            Toast.makeText(this, "No se pudo iniciar reconocimiento de voz", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int codigo, int resultado, @Nullable Intent data) {
        super.onActivityResult(codigo, resultado, data);

        if (codigo == CODIGO_VOZ && resultado == RESULT_OK && data != null) {

            ArrayList<String> resultados =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (resultados != null && !resultados.isEmpty()) {
                procesarComandoDeVoz(resultados.get(0).toLowerCase());
            }
        }
    }

    /* =====================================================
       PROCESAR COMANDO DE VOZ
       ===================================================== */
    private void procesarComandoDeVoz(String comando) {

        if (comando.contains("encender")) {
            enviarMQTTConReintento(TOPICO_CONTROL, "ON");

        } else if (comando.contains("apagar")) {
            enviarMQTTConReintento(TOPICO_CONTROL, "OFF");

        } else {
            Toast.makeText(this, "No entendí el comando", Toast.LENGTH_SHORT).show();
        }
    }
}
