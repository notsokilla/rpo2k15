package ru.iu3.fclient;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.util.Log;  // ← ← добавь для отладки

public class MainActivity extends AppCompatActivity {

    // Загрузка native-библиотек (ИСПРАВЛЕНО)
    static {
        System.loadLibrary("fclient");      // ← ← твоя библиотека из CMake
        System.loadLibrary("mbedcrypto");   // ← ← mbedtls
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tv = findViewById(R.id.sample_text);
        tv.setText(stringFromJNI());

        // ========== ТЕСТОВЫЕ ВЫЗОВЫ (как в методичке) ==========
        runTests();
    }

    // Метод для тестирования (добавь его!)
    private void runTests() {
        Log.d("TEST", "=== НАЧАЛО ТЕСТОВ ===");

        // 1. Тест RNG
        int rngResult = initRng();
        Log.d("TEST", "initRng() = " + rngResult);

        // 2. Тест randomBytes
        byte[] random = randomBytes(16);
        if (random != null) {
            Log.d("TEST", "randomBytes(16) = " + bytesToHex(random));
        }

        // 3. Тест 3DES - ИСПРАВЛЕННЫЙ КЛЮЧ!
        // 32 hex-символа = 16 байт (2-key 3DES)
        byte[] key = hexToBytes("0123456789ABCDEF0123456789ABCDEF");
        byte[] data = hexToBytes("000000000000000102");  // 9 байт

        Log.d("TEST", "Key length: " + key.length + " bytes");
        Log.d("TEST", "Data length: " + data.length + " bytes");

        byte[] encrypted = encrypt(key, data);
        if (encrypted != null && encrypted.length > 0) {
            Log.d("TEST", "Encrypted: " + bytesToHex(encrypted));

            byte[] decrypted = decrypt(key, encrypted);
            if (decrypted != null && decrypted.length > 0) {
                Log.d("TEST", "Decrypted: " + bytesToHex(decrypted));

                if (java.util.Arrays.equals(data, decrypted)) {
                    Log.i("TEST", "✅ 3DES TEST PASSED!");
                } else {
                    Log.e("TEST", "❌ Data mismatch!");
                }
            } else {
                Log.e("TEST", "❌ decrypt returned empty!");
            }
        } else {
            Log.e("TEST", "❌ encrypt returned empty! Key length: " + key.length);
        }

        Log.d("TEST", "=== КОНЕЦ ТЕСТОВ ===");
    }

    // Вспомогательный метод: строка HEX → байты
    private byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }

    // Вспомогательный метод: байты → строка HEX
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    // ========== NATIVE МЕТОДЫ ==========
    public native String stringFromJNI();
    public static native int initRng();
    public static native byte[] randomBytes(int no);
    public static native byte[] encrypt(byte[] key, byte[] data);
    public static native byte[] decrypt(byte[] key, byte[] data);
}