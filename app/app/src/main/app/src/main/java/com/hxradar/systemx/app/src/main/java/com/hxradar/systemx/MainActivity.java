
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
    private boolean speakerEnabled = true;

    private String lastAddress = "";

    private final List<String> commandHistory = new ArrayList<>();

    private static final int REQUEST_BLUETOOTH_PERMISSION = 100;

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

        if (radarContainer != null) {
            radarContainer.removeAllViews();
            radarContainer.addView(
                    new RadarView(this),
                    new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                    )
            );
        }
    }

    private void initializeVoice() {
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int languageResult =
                        tts.setLanguage(Locale.ENGLISH);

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
            speak("Bluetooth disconnected");
            bluetooth.disconnect();
            updateStatus(false);
            addLog("Bluetooth disconnected");
        });

        button(R.id.reconnect, v -> reconnect());

        button(R.id.autoStart, v -> {
            sendCommand("AUTO");
            speak("Automatic radar scanning started");
        });

        button(R.id.stopRadar, v -> {
            sendCommand("STOP");
            speak("Radar scanning stopped");
        });

        button(R.id.manualMode, v -> {
            sendCommand("MANUAL");
            speak("Manual mode activated");
        });

        button(R.id.scanAll, v -> {
            sendCommand("ALL");
            speak("Scanning all directions");
        });

        button(R.id.airForceMode, v -> {
            sendCommand("AIR_FORCE");
            speak("Air force mode activated");
        });

        button(R.id.thermalMode, v -> {
            sendCommand("THERMAL");
            speak("Thermal mode activated");
        });

        button(R.id.roboticMode, v -> {
            sendCommand("ROBOTIC");
            speak("Robotic mode activated");
        });

        button(R.id.normalMode, v -> {
            sendCommand("NORMAL");
            speak("Normal mode activated");
        });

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
        });

        button(R.id.speakerOff, v -> {
            speakerEnabled = false;

            if (tts != null) {
                tts.stop();
            }

            Toast.makeText(
                    this,
                    "Speaker disabled",
                    Toast.LENGTH_SHORT
            ).show();
        });

        button(R.id.playVoice, v -> {
            String message =
                    voiceText.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(
                        this,
                        "Enter an announcement first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            speak(message);
        });

        button(R.id.stopVoice, v -> {
            if (tts != null) {
                tts.stop();
            }
        });

        button(R.id.commandLog, v -> showCommandLog());
        button(R.id.commandMap, v -> showCommandMap());

        button(R.id.arduinoSketch, v ->
                showMessage(
                        "Arduino Sketch",
                        "The Arduino sketch is uploaded separately."
                )
        );

        button(R.id.help, v -> showMessage(
                "HX Radar System X - Help",
                "Connect your HC-05 first.\n\n"
                + "Use AUTO START for automatic scanning.\n\n"
                + "Use MANUAL MODE for manual control.\n\n"
                + "Use LEFT, CENTRE and RIGHT for manual direction.\n\n"
                + "Use AIR FORCE, THERMAL, ROBOTIC and NORMAL "
                + "to select the operating mode.\n\n"
                + "Enable Speaker for voice announcements."
        ));
    }

    private void button(int id, View.OnClickListener listener) {
        View view = findViewById(id);

        if (view instanceof Button) {
            view.setOnClickListener(listener);
        }
    }

    private boolean hasBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return checkSelfPermission(
                    Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED;
        }

        return true;
    }

    private void requestBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requestPermissions(
                    new String[]{
                            Manifest.permission.BLUETOOTH_CONNECT
                    },
                    REQUEST_BLUETOOTH_PERMISSION
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == REQUEST_BLUETOOTH_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showDevices();
            } else {
                showMessage(
                        "Bluetooth Permission",
                        "Bluetooth permission is required to connect to HC-05."
                );
            }
        }
    }

    private void showDevices() {

        if (!hasBluetoothPermission()) {
            requestBluetoothPermission();
            return;
        }

        BluetoothAdapter adapter =
                BluetoothAdapter.getDefaultAdapter();

        if (adapter == null) {
            showMessage(
                    "Bluetooth unavailable",
                    "This device does not support Bluetooth."
            );
            return;
        }

        if (!adapter.isEnabled()) {
            showMessage(
                    "Bluetooth is OFF",
                    "Turn on Bluetooth in your phone settings first."
            );
            return;
        }

        List<String> devices = deviceHelper.getPairedDevices();

        if (devices.isEmpty()) {
            showMessage(
                    "No paired devices",
                    "Pair your HC-05 module with your phone first."
            );
            return;
        }

        String[] deviceNames = devices.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Select HC-05 Device")
                .setItems(deviceNames, (dialog, which) -> {
                    String selected = deviceNames[which];
                    String[] parts = selected.split("\n");

                    if (parts.length >= 2) {
                        lastAddress = parts[1].trim();
                        connectDevice(lastAddress);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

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
                    addLog("Bluetooth connected: " + address);
                    speak("Bluetooth connection successful");

                    Toast.makeText(
                            this,
                            "HC-05 Connected",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {
                    addLog("Bluetooth connection failed");

                    Toast.makeText(
                            this,
                            "Connection failed",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });

        }).start();
    }

    private void reconnect() {

        if (lastAddress.isEmpty()) {
            showDevices();
            return;
        }

        if (!hasBluetoothPermission()) {
            requestBluetoothPermission();
            return;
        }

        bluetooth.disconnect();
        connectDevice(lastAddress);
    }

    private void updateStatus(boolean connected) {

        if (status == null) {
            return;
        }

        if (connected && bluetooth.isConnected()) {
            status.setText("RADAR READY | HC-05 CONNECTED");
            status.setTextColor(Color.GREEN);
        } else {
            status.setText("RADAR OFFLINE | HC-05 DISCONNECTED");
            status.setTextColor(Color.RED);
        }
    }

    private void sendCommand(String command) {

        if (bluetooth == null || !bluetooth.isConnected()) {
            Toast.makeText(
                    this,
                    "Connect HC-05 first",
                    Toast.LENGTH_SHORT
            ).show();

            addLog("Not sent - Bluetooth offline: " + command);
            return;
        }

        boolean sent = bluetooth.sendCommand(command);

        if (sent) {
            addLog("Sent: " + command);
        } else {
            addLog("Failed: " + command);
            updateStatus(false);

            Toast.makeText(
                    this,
                    "Command could not be sent",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void speak(String message) {

        if (!speakerEnabled || !ttsReady || tts == null) {
            return;
        }

        tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "HX_RADAR_VOICE"
        );
    }

    private void addLog(String message) {

        commandHistory.add(message);

        if (commandHistory.size() > 100) {
            commandHistory.remove(0);
        }
    }

    private void showCommandLog() {

        if (commandHistory.isEmpty()) {
            showMessage(
                    "Command Log",
                    "No commands recorded yet."
            );
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (String item : commandHistory) {
            builder.append("• ")
                    .append(item)
                    .append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("HX Radar Command Log")
                .setMessage(builder.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showCommandMap() {

        String commands =
                "RADAR COMMANDS\n\n"
                + "AUTO - Automatic scanning\n"
                + "MANUAL - Manual mode\n"
                + "STOP - Stop scanning\n"
                + "ALL - Scan all directions\n\n"

                + "DIRECTION COMMANDS\n\n"
                + "LEFT - Move left\n"
                + "CENTER - Move to centre\n"
                + "RIGHT - Move right\n\n"

                + "OPERATING MODES\n\n"
                + "AIR_FORCE - Air force mode\n"
                + "THERMAL - Thermal mode\n"
                + "ROBOTIC - Robotic mode\n"
                + "NORMAL - Normal mode\n\n"

                + "LED COMMANDS\n\n"
                + "GREEN_ON\n"
                + "RED_ON\n"
                + "YELLOW_ON\n"
                + "ALL_LEDS_OFF\n\n"

                + "BUZZER COMMANDS\n\n"
                + "BUZZER_ON\n"
                + "BUZZER_OFF\n\n"

                + "STATUS - Request system status";

        showMessage("Command Map", commands);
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
