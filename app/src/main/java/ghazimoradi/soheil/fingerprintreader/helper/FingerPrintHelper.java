package ghazimoradi.soheil.fingerprintreader.helper;

import android.app.KeyguardManager;
import android.content.Context;
import android.hardware.fingerprint.FingerprintManager;
import android.os.CancellationSignal;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

@SuppressWarnings("deprecation")
public class FingerPrintHelper {

    private final KeyguardManager keyguardManager;
    private final FingerprintManager fingerprintManager;
    private KeyStore keyStore;
    private Cipher cipher;

    private static final String KEY_NAME = "FingerPrintKey";
    private static final String ANDROID_KEY_STORE = "AndroidKeyStore";

    public FingerPrintHelper(AppCompatActivity activity) {
        keyguardManager = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        fingerprintManager = (FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
    }

    private void generateKey() {
        try {
            keyStore = KeyStore.getInstance(ANDROID_KEY_STORE);
            KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE);
            keyStore.load(null);

            if (keyStore.containsAlias(KEY_NAME)) {
                // If the key already exists, delete it
                keyStore.deleteEntry(KEY_NAME);
            }

            KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(
                    KEY_NAME,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                    .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
                    .setUserAuthenticationRequired(true)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7);

            keyGenerator.init(builder.build());
            keyGenerator.generateKey();
        } catch (Exception e) {
            Log.e("generateKeyError", e.getMessage(), e);
        }
    }

    private boolean cipherInit() {
        try {
            cipher = Cipher.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES + "/" +
                            KeyProperties.BLOCK_MODE_CBC + "/" +
                            KeyProperties.ENCRYPTION_PADDING_PKCS7
            );
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_NAME, null);
            if (secretKey == null) {
                Log.e("cipherInitError", "Key not found in keystore");
                return false;
            }
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return true;
        } catch (Exception e) {
            Log.e("cipherError", e.getMessage(), e);
            return false;
        }
    }

    public boolean isHardwareDetected() {
        return fingerprintManager.isHardwareDetected();
    }

    public boolean hasEnrolledFingerprints() {
        return fingerprintManager.hasEnrolledFingerprints();
    }

    public boolean isKeyguardSecure() {
        return keyguardManager.isKeyguardSecure();
    }

    public void authenticate(FingerprintManager.AuthenticationCallback callback) {
        generateKey();
        if (cipherInit()) {
            FingerprintManager.CryptoObject cryptoObject = new FingerprintManager.CryptoObject(cipher);
            CancellationSignal signal = new CancellationSignal();
            fingerprintManager.authenticate(cryptoObject, signal, 0, callback, null);
        }
    }
}