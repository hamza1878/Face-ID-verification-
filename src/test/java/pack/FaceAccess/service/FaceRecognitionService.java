package pack.FaceAccess.service;

import org.springframework.stereotype.Service;
import java.util.Base64;

@Service
public class FaceRecognitionService {

    public boolean validateImageQuality(String base64Image) {
        try {
            if (base64Image == null || base64Image.isEmpty()) {
                System.err.println("Image base64 est null ou vide");
                return false;
            }

            System.out.println("=== VALIDATION IMAGE ===");
            System.out.println("Longueur totale: " + base64Image.length());
            System.out.println("Débute par: " + base64Image.substring(0, Math.min(50, base64Image.length())));

            // Nettoyer le Base64
            String cleanBase64 = cleanBase64String(base64Image);

            System.out.println("Après nettoyage: " + cleanBase64.length());
            System.out.println("Premiers chars après nettoyage: " + cleanBase64.substring(0, Math.min(30, cleanBase64.length())));

            // Décoder l'image
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

            System.out.println("✓ Image décodée: " + imageBytes.length + " bytes");

            // Vérifier la taille minimum (100 bytes pour les tests)
            if (imageBytes.length < 100) {
                System.err.println("Image trop petite: " + imageBytes.length);
                return false;
            }

            if (imageBytes.length > 10_000_000) {
                System.err.println("Image trop grande: " + imageBytes.length);
                return false;
            }

            return true;

        } catch (IllegalArgumentException e) {
            System.err.println("Erreur décodage Base64: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Erreur validation image: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public byte[] extractFaceFeatures(String base64Image) {
        try {
            if (base64Image == null || base64Image.isEmpty()) {
                System.err.println("extractFaceFeatures: Image base64 est null ou vide");
                return null;
            }

            System.out.println("=== EXTRACTION DES CARACTÉRISTIQUES ===");
            System.out.println("Longueur Base64 reçue: " + base64Image.length());
            System.out.println("100 premiers caractères: " + base64Image.substring(0, Math.min(100, base64Image.length())));

            // Nettoyer la chaîne base64
            String cleanBase64 = cleanBase64String(base64Image);

            System.out.println("Après nettoyage - longueur: " + cleanBase64.length());
            System.out.println("100 premiers caractères nettoyés: " + cleanBase64.substring(0, Math.min(100, cleanBase64.length())));

            // Vérifier que c'est bien du Base64
            if (cleanBase64.length() % 4 != 0) {
                System.err.println("⚠️ Longueur Base64 invalide (doit être multiple de 4): " + cleanBase64.length());
                // Ajouter du padding si nécessaire
                while (cleanBase64.length() % 4 != 0) {
                    cleanBase64 += "=";
                }
                System.out.println("Après ajout padding: " + cleanBase64.length());
            }

            // Décoder l'image
            System.out.println("Tentative de décodage...");
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

            System.out.println("✓ Image décodée avec succès: " + imageBytes.length + " bytes");

            return imageBytes;

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Erreur décodage Base64:");
            System.err.println("Message: " + e.getMessage());
            System.err.println("Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));
            e.printStackTrace();
            throw new RuntimeException("Format Base64 invalide - vérifiez que l'image est correctement encodée");
        } catch (Exception e) {
            System.err.println("❌ Erreur extraction: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'extraction: " + e.getMessage());
        }
    }

    public double compareFaces(byte[] storedFeatures, byte[] capturedFeatures) {
        try {
            if (storedFeatures == null || capturedFeatures == null) {
                System.err.println("compareFaces: Une des images est null");
                return 0.0;
            }

            if (storedFeatures.length == 0 || capturedFeatures.length == 0) {
                System.err.println("compareFaces: Une des images est vide");
                return 0.0;
            }

            System.out.println("=== COMPARAISON DES VISAGES ===");
            System.out.println("Image stockée: " + storedFeatures.length + " bytes");
            System.out.println("Image capturée: " + capturedFeatures.length + " bytes");

            // TEMPORAIRE: Comparaison basique basée sur la taille
            double sizeDifference = Math.abs(storedFeatures.length - capturedFeatures.length);
            double maxSize = Math.max(storedFeatures.length, capturedFeatures.length);
            double similarity = (1 - (sizeDifference / maxSize)) * 100;

            System.out.println("Similarité calculée: " + String.format("%.2f", similarity) + "%");

            return similarity;

        } catch (Exception e) {
            System.err.println("Erreur comparaison: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }

    /**
     * Nettoie la chaîne Base64 en retirant les préfixes et espaces
     */
    private String cleanBase64String(String base64Image) {
        if (base64Image == null || base64Image.isEmpty()) {
            return "";
        }

        String cleaned = base64Image.trim();

        // Retirer le préfixe data:image/...;base64,
        if (cleaned.startsWith("data:")) {
            int commaIndex = cleaned.indexOf(",");
            if (commaIndex != -1) {
                cleaned = cleaned.substring(commaIndex + 1);
            }
        }

        // Retirer les espaces, retours à la ligne, etc.
        cleaned = cleaned.replaceAll("\\s+", "");

        // Retirer le préfixe "url(" et ")" si présent
        if (cleaned.startsWith("url(")) {
            cleaned = cleaned.substring(4);
            if (cleaned.endsWith(")")) {
                cleaned = cleaned.substring(0, cleaned.length() - 1);
            }
            // Re-traiter si data: est après url(
            if (cleaned.startsWith("data:")) {
                int commaIndex = cleaned.indexOf(",");
                if (commaIndex != -1) {
                    cleaned = cleaned.substring(commaIndex + 1);
                }
            }
        }

        return cleaned;
    }
}