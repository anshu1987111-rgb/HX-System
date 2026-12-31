package com.hxradar.systemx;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BluetoothDeviceHelper {

    private final BluetoothAdapter adapter;

    public BluetoothDeviceHelper() {
        adapter = BluetoothAdapter.getDefaultAdapter();
    }

    @SuppressLint("MissingPermission")
    public List<String> getPairedDevices() {

        List<String> devices = new ArrayList<>();

        if (adapter == null || !adapter.isEnabled()) {
            return devices;
        }

        Set<BluetoothDevice> pairedDevices =
                adapter.getBondedDevices();

        for (BluetoothDevice device : pairedDevices) {
            String name = device.getName();

            if (name == null) {
                name = "Unknown device";
            }

            devices.add(name + "\n" + device.getAddress());
        }

        return devices;
    }
}
