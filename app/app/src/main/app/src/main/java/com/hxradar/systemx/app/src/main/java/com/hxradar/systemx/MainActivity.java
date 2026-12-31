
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
        if (tts != null) tts.stop();

        Toast.makeText(this,
                "Speaker disabled",
                Toast.LENGTH_SHORT).show();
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
                    "The Arduino sketch is uploaded separately."));

    button(R.id.help, v -> showMessage(
            "HX Radar System X - Help",
            "Connect your HC-05 first.\n\n"
            + "Use AUTO START for automatic scanning.\n\n"
            + "Use MANUAL MODE for manual control.\n\n"
            + "Enable Speaker for voice announcements."
    ));
}
