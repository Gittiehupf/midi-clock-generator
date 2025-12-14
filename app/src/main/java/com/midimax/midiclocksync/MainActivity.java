package com.midimax.midiclocksync;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbConstants;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    
    private static final byte MIDI_CLOCK = (byte) 0xF8;
    private static final byte MIDI_START = (byte) 0xFA;
    private static final byte MIDI_STOP = (byte) 0xFC;
    private static final byte MIDI_CONTINUE = (byte) 0xFB;
    
    private static final int MIDI_CLOCK_PPQ = 24; // Pulses Per Quarter Note
    private static final int MIN_BPM = 30;
    private static final int MAX_BPM = 300;
    private static final int DEFAULT_BPM = 120;
    
    private TextView bpmText;
    private SeekBar bpmSeekBar;
    private Button startStopButton;
    private Button connectButton;
    private Spinner deviceSpinner;
    private TextView statusText;
    private TextView clockPulseText;
    
    private UsbManager usbManager;
    private UsbDevice selectedDevice;
    private UsbDeviceConnection deviceConnection;
    private UsbEndpoint outputEndpoint;
    private UsbInterface midiInterface;
    
    private ScheduledExecutorService clockExecutor;
    private Handler uiHandler;
    private boolean isClockRunning = false;
    private int currentBPM = DEFAULT_BPM;
    private long pulseIntervalMs;
    private int pulseCount = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupUsbManager();
        setupListeners();
        updateBpmDisplay();
        calculatePulseInterval();
    }
    
    private void initializeViews() {
        bpmText = findViewById(R.id.bpm_text);
        bpmSeekBar = findViewById(R.id.bpm_seekbar);
        startStopButton = findViewById(R.id.start_stop_button);
        connectButton = findViewById(R.id.connect_button);
        deviceSpinner = findViewById(R.id.device_spinner);
        statusText = findViewById(R.id.status_text);
        clockPulseText = findViewById(R.id.clock_pulse_text);
        
        uiHandler = new Handler(Looper.getMainLooper());
        
        // Setup BPM seekbar
        bpmSeekBar.setMax(MAX_BPM - MIN_BPM);
        bpmSeekBar.setProgress(DEFAULT_BPM - MIN_BPM);
    }
    
    private void setupUsbManager() {
        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        updateDeviceList();
    }
    
    private void setupListeners() {
        bpmSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentBPM = MIN_BPM + progress;
                    updateBpmDisplay();
                    calculatePulseInterval();
                    if (isClockRunning) {
                        restartClock();
                    }
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        startStopButton.setOnClickListener(v -> toggleClock());
        connectButton.setOnClickListener(v -> connectToDevice());
    }
    
    private void updateBpmDisplay() {
        bpmText.setText(String.format("BPM: %d", currentBPM));
    }
    
    private void calculatePulseInterval() {
        // Calculate interval between MIDI clock pulses
        // 24 pulses per quarter note, 4 quarter notes per beat
        // So we have 96 pulses per beat
        double pulsesPerSecond = (currentBPM * MIDI_CLOCK_PPQ) / 60.0;
        pulseIntervalMs = (long) (1000.0 / pulsesPerSecond);
    }
    
    private void updateDeviceList() {
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        java.util.List<String> deviceNames = new java.util.ArrayList<>();
        
        Iterator<UsbDevice> deviceIterator = deviceList.values().iterator();
        while (deviceIterator.hasNext()) {
            UsbDevice device = deviceIterator.next();
            String deviceName = device.getProductName() != null ? 
                device.getProductName() : device.getDeviceName();
            deviceNames.add(deviceName);
        }
        
        if (deviceNames.isEmpty()) {
            deviceNames.add("No MIDI devices found");
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, deviceNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        deviceSpinner.setAdapter(adapter);
    }
    
    private void connectToDevice() {
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        
        if (deviceList.isEmpty()) {
            showStatus("No USB devices found");
            return;
        }
        
        // Get the first available device (in a real app, you'd have a proper device selection dialog)
        selectedDevice = deviceList.values().iterator().next();
        
        if (usbManager.hasPermission(selectedDevice)) {
            openDevice();
        } else {
            // Request permission (in a real app, you'd use a proper permission request)
            showStatus("USB permission required");
        }
    }
    
    private void openDevice() {
        try {
            deviceConnection = usbManager.openDevice(selectedDevice);
            if (deviceConnection == null) {
                showStatus("Failed to open device");
                return;
            }
            
            // Find MIDI interface
            for (int i = 0; i < selectedDevice.getInterfaceCount(); i++) {
                UsbInterface intf = selectedDevice.getInterface(i);
                if (intf.getInterfaceClass() == 1 && intf.getInterfaceSubclass() == 3) { // MIDI class
                    midiInterface = intf;
                    deviceConnection.claimInterface(midiInterface, true);
                    
                    // Find output endpoint
                    for (int j = 0; j < midiInterface.getEndpointCount(); j++) {
                        UsbEndpoint ep = midiInterface.getEndpoint(j);
                        if (ep.getDirection() == UsbConstants.USB_DIR_OUT) {
                            outputEndpoint = ep;
                            break;
                        }
                    }
                    
                    if (outputEndpoint != null) {
                        showStatus("Connected to " + selectedDevice.getProductName());
                        startStopButton.setEnabled(true);
                        return;
                    }
                }
            }
            
            showStatus("No MIDI interface found");
            
        } catch (Exception e) {
            showStatus("Connection error: " + e.getMessage());
        }
    }
    
    private void toggleClock() {
        if (isClockRunning) {
            stopClock();
        } else {
            startClock();
        }
    }
    
    private void startClock() {
        if (deviceConnection == null || outputEndpoint == null) {
            showStatus("Please connect to a MIDI device first");
            return;
        }
        
        isClockRunning = true;
        startStopButton.setText("Stop Clock");
        
        // Send MIDI Start command
        sendMidiMessage(MIDI_START);
        
        // Start the clock pulse generation
        clockExecutor = Executors.newSingleThreadScheduledExecutor();
        clockExecutor.scheduleAtFixedRate(this::sendClockPulse, 0, pulseIntervalMs, TimeUnit.MILLISECONDS);
        
        showStatus("Clock started at " + currentBPM + " BPM");
    }
    
    private void stopClock() {
        if (clockExecutor != null) {
            clockExecutor.shutdown();
            clockExecutor = null;
        }
        
        // Send MIDI Stop command
        sendMidiMessage(MIDI_STOP);
        
        isClockRunning = false;
        startStopButton.setText("Start Clock");
        pulseCount = 0;
        updatePulseDisplay();
        
        showStatus("Clock stopped");
    }
    
    private void restartClock() {
        if (isClockRunning) {
            stopClock();
            startClock();
        }
    }
    
    private void sendClockPulse() {
        if (isClockRunning && deviceConnection != null && outputEndpoint != null) {
            sendMidiMessage(MIDI_CLOCK);
            pulseCount++;
            
            // Update UI on main thread
            uiHandler.post(this::updatePulseDisplay);
        }
    }
    
    private void sendMidiMessage(byte message) {
        try {
            byte[] data = new byte[] { message };
            deviceConnection.bulkTransfer(outputEndpoint, data, data.length, 1000);
        } catch (Exception e) {
            uiHandler.post(() -> showStatus("MIDI send error: " + e.getMessage()));
        }
    }
    
    private void updatePulseDisplay() {
        clockPulseText.setText("Pulses: " + pulseCount);
    }
    
    private void showStatus(final String message) {
        uiHandler.post(() -> {
            statusText.setText(message);
            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopClock();
        if (deviceConnection != null) {
            try {
                if (midiInterface != null) {
                    deviceConnection.releaseInterface(midiInterface);
                }
                deviceConnection.close();
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
}