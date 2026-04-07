package ghazimoradi.soheil.fingerprintreader.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.fingerprint.FingerprintManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import ghazimoradi.soheil.fingerprintreader.helper.FingerPrintHelper;
import ghazimoradi.soheil.fingerprintreader.databinding.ActivityAuthenticationBinding;

@SuppressWarnings("deprecation")
public class AuthenticationActivity extends BaseActivity {

    private ActivityAuthenticationBinding binding;

    private final Handler handler = new Handler();

    private static final String FINGER_PRINT_PERMISSION = Manifest.permission.USE_FINGERPRINT;
    private static final int FINGER_PRINT_PERMISSION_CODE = 0;

    @Override
    @SuppressLint("SetTextI18n")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthenticationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        checkPermissions();
        FingerPrintHelper fingerPrintHelper = new FingerPrintHelper(this);

        if (!hasPermission()) {
            binding.tvError.setText("Finger permission not granted!");
        } else if (fingerPrintHelper.isHardwareDetected()) {
            if (!fingerPrintHelper.hasEnrolledFingerprints()) {
                binding.tvError.setText("there isn't registered finger print in settings please register one!");
            } else if (!fingerPrintHelper.isKeyguardSecure()) {
                binding.tvError.setText("Lock screen security not enabled in settings");
            } else {
                fingerPrintHelper.authenticate(new FingerprintManager.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        binding.tvError.setText("Fingerprint Authentication Error: \n" + errString);
                    }

                    @Override
                    public void onAuthenticationHelp(int helpCode, CharSequence helpString) {
                        if (!(String.valueOf(helpString).isEmpty()))
                            Toast.makeText(AuthenticationActivity.this, helpString, Toast.LENGTH_SHORT).show();
                    }

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onAuthenticationSucceeded(FingerprintManager.AuthenticationResult result) {
                        binding.tvError.setText("Fingerprint Authentication Succeeded");
                        binding.tvError.setTextColor(Color.rgb(50, 200, 50));
                        handler.postDelayed(() -> {
                            Intent intent = new Intent(AuthenticationActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        }, 1000);
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        binding.tvError.setText("Fingerprint Authentication failed!");
                    }
                });
            }
        } else {
            binding.tvError.setText("your device doesn't support finger print!");
        }
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private boolean hasPermission() {
        return ActivityCompat.checkSelfPermission(this, FINGER_PRINT_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private void checkPermissions() {
        if (!hasPermission()) {
            ActivityCompat.requestPermissions(this, new String[]{FINGER_PRINT_PERMISSION}, FINGER_PRINT_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == FINGER_PRINT_PERMISSION_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_DENIED) {
                Toast.makeText(this, "Finger print permission denied!", Toast.LENGTH_LONG).show();
                finish();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}