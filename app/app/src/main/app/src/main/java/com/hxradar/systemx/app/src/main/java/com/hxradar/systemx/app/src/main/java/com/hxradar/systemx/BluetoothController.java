package com.hxradar.systemx;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.annotation.SuppressLint;

import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothController {

    private BluetoothSocket socket;
    private OutputStream outputStream;
    private final BluetoothAdapter adapter;

    private static final UUID SPP_UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public BluetoothController() {
        adapter = BluetoothAdapter.getDefaultAdapter();
    }

    @SuppressLint("MissingPermission")
    public boolean connect(String address) {
        try {
            if (adapter == null || !adapter.isEnabled()) {
                return false;
            }

            BluetoothDevice device = adapter.getRemoteDevice(address);
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
            socket.connect();
            outputStream = socket.getOutputStream();
            return true;

        } catch (Exception e) {
            disconnect();
            return false;
        }
    }

    public boolean sendCommand(String command) {
        try {
            if (socket == null || !socket.isConnected()
                    || outputStream == null) {
                return false;
            }

            outputStream.write((command + "\n").getBytes("UTF-8"));
            outputStream.flush();
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected();
    }

    public void disconnect() {
        try {
            if (outputStream != null) outputStream.close();
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        outputStream = null;
        socket = null;
    }
}
