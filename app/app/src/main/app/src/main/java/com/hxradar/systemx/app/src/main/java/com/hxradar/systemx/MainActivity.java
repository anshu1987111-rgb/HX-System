
package com.hxradar.systemx;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private BluetoothController bluetooth;
    private BluetoothDeviceHelper deviceHelper;

    private TextView status;
    private EditText voiceText;

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean speakerEnabled = false;

    private String lastAddress = "";
    private final List<String> commandHistory = new ArrayList<>();

    private static final int BT_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bluetooth = new BluetoothController();
        deviceHelper = new BluetoothDeviceHelper();

        initializeViews();
        initializeRadar();
        initializeVoice();
        initializeButtons();

        updateStatus(false);
    }

    private void initializeViews() {
        status = findViewById(R.id.status);
        voiceText = findViewById(R.id.voiceText);
    }

    private void initializeRadar() {
        FrameLayout radarContainer =
                findViewById(R.id.radarContainer);

        RadarView radarView = new RadarView(this);

        radarContainer.addView(
                radarView,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );
    }

    private void initializeVoice() {
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int languageResult =
                        tts.setLanguage(Locale.UK);

                ttsReady =
                        languageResult != TextToSpeech.LANG_MISSING_DATA
                        && languageResult != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void initializeButtons() {

        button(R.id.connect, v -> showDevices());

        button(R.id.devices, v -> showDevices());

        button(R.id.disconnect, v -> {
            bluetooth.disconnect();
            updateStatus(false);
            addLog("Bluetooth disconnected");
        });

        button(R.id.reconnect, v -> reconnect());

        button(R.id.autoStart, v -> sendCommand("AUTO"));

        button(R.id.stopRadar, v -> sendCommand("STOP"));

        button(R.id.manualMode, v -> sendCommand("MANUAL"));

        button(R.id.scanAll, v -> sendCommand("ALL"));

        button(R.id.left, v -> sendCommand("LEFT"));

        button(R.id.centre, v -> sendCommand("CENTER"));

        button(R.id.right, v -> sendCommand("RIGHT"));

        button(R.id.buzzerOn, v -> sendCommand("BUZZER_ON"));

        button(R.id.buzzerOff, v -> sendCommand("BUZZER_OFF"));

        button(R.id.yellowLed, v -> sendCommand("YELLOW_ON"));

        button(R.id.redLed, v -> sendCommand("RED_ON"));

        button(R.id.greenLed, v -> sendCommand("GREEN_ON"));

        button(R.id.allLedOff, v -> sendCommand("ALL_LEDS_OFF"));

        button(R.id.requestStatus, v -> sendCommand("STATUS"));

        button(R.id.speakerOn, v -> {
            speakerEnabled = true;
            speak("Speaker announcements enabled");
            Toast.makeText(this,
                    "Speaker enabled", Toast.LENGTH_SHORT).show();
        });

        button(R.id.speakerOff, v -> {
            speakerEnabled = false;
            if (tts != null) tts.stop();
            Toast.makeText(this,
                    "Speaker disabled", Toast.LENGTH_SHORT).show();
        });

        button(R.id.playVoice, v -> {
            String message = voiceText.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(this,
                        "Enter an announcement first",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            speak(message);
        });

        button(R.id.stopVoice, v -> {
            if (tts != null) tts.stop();
        });

        button(R.id.commandLog, v -> showCommandLog());

        button(R.id.commandMap, v -> showCommandMap());

        button(R.id.arduinoSketch, v ->
                showMessage("Arduino Sketch",
                        "The Arduino sketch is uploaded separately. "
                        + "The app sends commands to the HC-05 module."));

        button(R.id.help, v -> showMessage(
                "HX Radar System X - Help",
                "1. Pair your HC-05 in Android Bluetooth settings.\n\n"
                + "2. Press CONNECT and select the paired HC-05.\n\n"
                + "3. Use AUTO START or MANUAL MODE.\n\n"
                + "4. Use LEFT, CENTRE and RIGHT for direction control.\n\n"
                + "5. Use the LED and buzzer buttons for their controls.\n\n"
                + "6. Enable Speaker to use phone voice announcements."
        ));
    }

    private void button(int id, View.OnClickListener listener) {
        Button b = findViewById(id);
        b.setOnClickListener(listener);
    }

    private boolean hasBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= 31) {
            return checkSelfPermission(
                    Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= 31
                && !hasBluetoothPermission()) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.BLUETOOTH_CONNECT
                    },
                    BT_PERMISSION_REQUEST
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == BT_PERMISSION_REQUEST) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showDevices();
            } else {
                Toast.makeText(this,
                        "Bluetooth permission is required",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showDevices() {

        if (!hasBluetoothPermission()) {
            requestBluetoothPermission();
            return;
        }

        List<String> devices = deviceHelper.getPairedDevices();

        if (devices.isEmpty()) {
            showMessage(
                    "No paired devices",
                    "First pair your HC-05 module in Android Bluetooth settings, "
                    + "then return to this app."
            );
            return;
        }

        String[] names = devices.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("SELECT HC-05 DEVICE")
                .setItems(names, (dialog, which) -> {
                    String selected = devices.get(which);
                    String[] parts = selected.split("\n");

                    if (parts.length >= 2) {
                        lastAddress = parts[1].trim();
                        connectDevice(lastAddress);
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    @SuppressLint("MissingPermission")
    private void connectDevice(String address) {

        if (!hasBluetoothPermission()) {
            requestBluetoothPermission();
            return;
        }

        status.setText("CONNECTING TO HC-05...");
        status.setTextColor(Color.YELLOW);

        new Thread(() -> {
            boolean connected = bluetooth.connect(address);

            runOnUiThread(() -> {
                updateStatus(connected);

                if (connected) {
                    addLog("HC-05 connected: " + address);
                    speak("Bluetooth connection successful");
                } else {
                    addLog("Bluetooth connection failed");
                    Toast.makeText(this,
                            "Connection failed. Check HC-05 pairing.",
                            Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void reconnect() {

        if (lastAddress.isEmpty()) {
            showDevices();
            return;
        }

        connectDevice(lastAddress);
    }

    private void updateStatus(boolean connected) {

        if (connected) {
            status.setText("RADAR ONLINE | HC-05 CONNECTED");
            status.setTextColor(Color.GREEN);
        } else {
            status.setText("RADAR OFFLINE | HC-05");
            status.setTextColor(Color.RED);
        }
    }

    private void sendCommand(String command) {

        if (!bluetooth.isConnected()) {
            Toast.makeText(this,
                    "Connect HC-05 first",
                    Toast.LENGTH_SHORT).show();
            updateStatus(false);
            return;
        }

        boolean sent = bluetooth.sendCommand(command);

        if (sent) {
            addLog("Sent: " + command);
        } else {
            addLog("Failed: " + command);
            updateStatus(false);
        }
    }

    private void speak(String message) {

        if (!bluetooth.isConnected()) {
            Toast.makeText(this,
                    "Connect HC-05 first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!speakerEnabled) {
            Toast.makeText(this,
                    "Turn Speaker ON first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (tts != null && ttsReady) {
            tts.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "HX_RADAR_VOICE"
            );
        } else {
            Toast.makeText(this,
                    "Voice engine is not ready",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addLog(String message) {
        commandHistory.add(message);
    }

    private void showCommandLog() {

        if (commandHistory.isEmpty()) {
            showMessage("Command Log", "No commands recorded yet.");
            return;
        }

        StringBuilder text = new StringBuilder();

        for (String item : commandHistory) {
            text.append("• ").append(item).append("\n");
        }

        showMessage("COMMAND LOG", text.toString());
    }

    private void showCommandMap() {

        showMessage(
                "COMMAND MAP",
                "AUTO - Automatic radar scan\n"
                + "MANUAL - Manual mode\n"
                + "LEFT - Move left\n"
                + "CENTER - Move to centre\n"
                + "RIGHT - Move right\n"
                + "ALL - Scan all directions\n"
                + "STOP - Stop radar\n"
                + "STATUS - Request status\n"
                + "GREEN_ON - Green LED\n"
                + "RED_ON - Red LED\n"
                + "YELLOW_ON - Yellow LED\n"
                + "ALL_LEDS_OFF - Turn LEDs off\n"
                + "BUZZER_ON - Buzzer on\n"
                + "BUZZER_OFF - Buzzer off"
        );
    }

    private void showMessage(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        if (bluetooth != null) {
            bluetooth.disconnect();
        }

        super.onDestroy();
    }
}
