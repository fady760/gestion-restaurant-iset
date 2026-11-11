package com.unimeal.nabeul.utils;

import android.graphics.Bitmap;
import android.util.Log;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.EnumMap;
import java.util.Map;

/**
 * Utilitaires de génération de QR codes pour UniMeal.
 * Utilise la bibliothèque ZXing (com.google.zxing).
 */
public final class QRCodeUtils {

    private static final String TAG = "QRCodeUtils";

    // ─── Constructeur privé ───────────────────────────────────────────────────
    private QRCodeUtils() {}

    // ─────────────────────────────────────────────────────────────────────────
    //  Génération de QR code
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Génère un QR code sous forme de {@link Bitmap} à partir d'un contenu textuel.
     *
     * <p>La couleur des modules est noire ({@code 0xFF000000}) sur fond blanc
     * ({@code 0xFFFFFFFF}). La correction d'erreurs est définie au niveau H
     * pour une meilleure robustesse.</p>
     *
     * @param content texte ou URL à encoder dans le QR code
     * @param size    largeur et hauteur du Bitmap en pixels
     * @return {@link Bitmap} représentant le QR code,
     *         ou {@code null} si une erreur survient
     */
    public static Bitmap generateQRCode(String content, int size) {
        if (content == null || content.trim().isEmpty()) {
            Log.w(TAG, "generateQRCode – contenu vide ou null.");
            return null;
        }

        // Paramètres d'encodage ZXing
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET,       "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION,    com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN,              1);   // marge minimale autour du QR code

        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);

            // Conversion de la BitMatrix en Bitmap Android
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    // Module noir = true, fond blanc = false
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            return bitmap;

        } catch (WriterException e) {
            Log.e(TAG, "generateQRCode – erreur lors de l'encodage ZXing.", e);
            return null;
        }
    }
}
