package com.carlos.frutipro;

import android.content.Context;
import android.util.Log;

import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import info.mqtt.android.service.MqttAndroidClient;

/**
 * Clase para gestionar la conexión y comunicación con un broker MQTT.
 * Encapsula conexión, suscripción, publicación y recepción de mensajes.
 */
public class MqttManager {

    private static final String TAG = "MqttManager";
    private static final String SERVIDOR_MQTT = "tcp://broker.emqx.io:1883";

    private final MqttAndroidClient clienteMqtt;
    private final ListenerMensaje listener;

    /**
     * Interfaz para enviar mensajes recibidos hacia el Activity.
     */
    public interface ListenerMensaje {
        void alRecibirMensaje(String topic, String mensaje);
    }

    /**
     * Constructor: inicializa el cliente MQTT y se conecta automáticamente.
     */
    public MqttManager(Context context, ListenerMensaje listener) {
        this.listener = listener;

        // Genera un ID único para el cliente
        String idCliente = MqttClient.generateClientId();

        // Cliente MQTT para Android
        clienteMqtt = new MqttAndroidClient(context, SERVIDOR_MQTT, idCliente);

        conectar();
    }

    // -------------------------------------------------------------------------
    // MÉTODO PARA CONECTARSE AL BROKER MQTT
    // -------------------------------------------------------------------------
    private void conectar() {
        MqttConnectOptions opciones = new MqttConnectOptions();
        opciones.setAutomaticReconnect(true);
        opciones.setCleanSession(true);

        clienteMqtt.connect(opciones, null, new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
                Log.d(TAG, "Conectado al broker MQTT");
                configurarCallback();
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable excepcion) {
                Log.e(TAG, "Error al conectar: " + excepcion.getMessage());
            }
        });
    }

    // -------------------------------------------------------------------------
    // CONFIGURAR CALLBACK PARA RECIBIR EVENTOS DEL BROKER
    // -------------------------------------------------------------------------
    private void configurarCallback() {
        clienteMqtt.setCallback(new MqttCallback() {

            @Override
            public void connectionLost(Throwable causa) {
                Log.e(TAG, "Conexión perdida: " + causa.getMessage());
            }

            @Override
            public void messageArrived(String topic, MqttMessage mensaje) {
                String contenido = new String(mensaje.getPayload());
                Log.d(TAG, "Mensaje recibido [" + topic + "]: " + contenido);

                if (listener != null) {
                    listener.alRecibirMensaje(topic, contenido);
                }
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                Log.d(TAG, "Entrega de mensaje completada");
            }
        });
    }

    // -------------------------------------------------------------------------
    // SUSCRIBIRSE A UN TOPIC
    // -------------------------------------------------------------------------
    public void suscribirse(String topic) {
        clienteMqtt.subscribe(topic, 0, null, new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
                Log.d(TAG, "Suscrito al topic: " + topic);
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable excepcion) {
                Log.e(TAG, "Error al suscribirse: " + excepcion.getMessage());
            }
        });
    }

    // -------------------------------------------------------------------------
    // PUBLICAR MENSAJE EN UN TOPIC
    // -------------------------------------------------------------------------
    public void publicar(String topic, String mensaje) {
        try {
            MqttMessage mensajeMqtt = new MqttMessage(mensaje.getBytes());

            clienteMqtt.publish(topic, mensajeMqtt, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    Log.d(TAG, "Mensaje publicado [" + topic + "]: " + mensaje);
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable excepcion) {
                    Log.e(TAG, "Error al publicar: " + excepcion.getMessage());
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error interno al publicar: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // DESCONECTARSE DEL BROKER MQTT
    // -------------------------------------------------------------------------
    public void desconectar() {
        clienteMqtt.disconnect(null, new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
                Log.d(TAG, "Desconectado del broker MQTT");
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable excepcion) {
                Log.e(TAG, "Error al desconectar: " + excepcion.getMessage());
            }
        });
    }
}
