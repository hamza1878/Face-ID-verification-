package pack.FaceAccess.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import pack.FaceAccess.dto.*;
import pack.FaceAccess.entity.User;
import pack.FaceAccess.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class FaceIdService {

    private final UserRepository userRepository;
    private final FaceRecognitionService faceRecognitionService;

    private static final double VERIFICATION_THRESHOLD = 80.0;

    public FaceIdService(UserRepository userRepository, FaceRecognitionService faceRecognitionService) {
        this.userRepository = userRepository;
        this.faceRecognitionService = faceRecognitionService;
    }

    @Transactional
    public FaceVerificationResponse verifyFace(FaceVerificationRequest request) {
        FaceVerificationResponse response = new FaceVerificationResponse();

        try {
            // Validation des données d'entrée
            if (request.getUsername() == null || request.getUsername().isEmpty()) {
                response.setVerified(false);
                response.setMessage("Nom d'utilisateur requis");
                response.setConfidence(0.0);
                return response;
            }

            if (request.getFaceImageBase64() == null || request.getFaceImageBase64().isEmpty()) {
                response.setVerified(false);
                response.setMessage("Image requise");
                response.setConfidence(0.0);
                return response;
            }

            response.setUsername(request.getUsername());

            // Récupérer l'utilisateur
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Vérifier si Face ID est activé
            if (!user.getFaceIdEnabled()) {
                response.setVerified(false);
                response.setMessage("Face ID non activé pour cet utilisateur");
                response.setConfidence(0.0);
                return response;
            }

            // Vérifier que l'utilisateur a des données faciales enregistrées
            if (user.getFaceData() == null || user.getFaceData().length == 0) {
                response.setVerified(false);
                response.setMessage("Aucune donnée faciale enregistrée");
                response.setConfidence(0.0);
                return response;
            }

            System.out.println("=== DEBUG VERIFICATION ===");
            System.out.println("Username: " + request.getUsername());
            System.out.println("Image Base64 length: " + request.getFaceImageBase64().length());
            System.out.println("Stored face data length: " + user.getFaceData().length);

            // Extraire les caractéristiques de l'image capturée
            byte[] capturedFeatures = faceRecognitionService.extractFaceFeatures(request.getFaceImageBase64());

            if (capturedFeatures == null || capturedFeatures.length == 0) {
                response.setVerified(false);
                response.setMessage("Impossible d'extraire les caractéristiques du visage");
                response.setConfidence(0.0);
                return response;
            }

            // Comparer avec les données enregistrées
            double confidence = faceRecognitionService.compareFaces(user.getFaceData(), capturedFeatures);

            boolean verified = confidence >= VERIFICATION_THRESHOLD;

            if (verified) {
                user.setLastVerifiedAt(LocalDateTime.now());
                userRepository.save(user);
            }

            response.setVerified(verified);
            response.setConfidence(confidence);
            response.setMessage(verified ? "Vérification réussie" : "Visage non reconnu (confiance: " + confidence + "%)");

            return response;

        } catch (Exception e) {
            System.err.println("Erreur dans verifyFace: " + e.getMessage());
            e.printStackTrace();
            response.setVerified(false);
            response.setMessage("Erreur: " + e.getMessage());
            response.setConfidence(0.0);
            return response;
        }
    }
    @Transactional
    public FaceVerificationResponse registerFace(FaceRegistrationRequest request) {
        try {
            // Validation
            if (request.getUsername() == null || request.getUsername().isEmpty()) {
                throw new RuntimeException("Nom d'utilisateur requis");
            }

            if (request.getFaceImageBase64() == null || request.getFaceImageBase64().isEmpty()) {
                throw new RuntimeException("Image requise");
            }

            // Vérifier si l'utilisateur existe déjà
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                throw new RuntimeException("Utilisateur déjà enregistré");
            }

            System.out.println("=== DEBUG REGISTRATION ===");
            System.out.println("Username: " + request.getUsername());
            System.out.println("Email: " + request.getEmail());
            System.out.println("Image Base64 length: " + request.getFaceImageBase64().length());
            System.out.println("First 50 chars: " + request.getFaceImageBase64().substring(0, Math.min(50, request.getFaceImageBase64().length())));

            // COMMENTEZ TEMPORAIREMENT LA VALIDATION
            // if (!faceRecognitionService.validateImageQuality(request.getFaceImageBase64())) {
            //     throw new RuntimeException("Image de mauvaise qualité");
            // }

            // Extraire les caractéristiques faciales
            byte[] faceFeatures = faceRecognitionService.extractFaceFeatures(request.getFaceImageBase64());

            if (faceFeatures == null || faceFeatures.length == 0) {
                throw new RuntimeException("Impossible d'extraire les caractéristiques du visage");
            }

            System.out.println("Face features extracted: " + faceFeatures.length + " bytes");

            // Créer et sauvegarder l'utilisateur
            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setFaceData(faceFeatures);
            user.setFaceIdEnabled(true);
            user.setRegisteredAt(LocalDateTime.now());

            userRepository.save(user);

            FaceVerificationResponse response = new FaceVerificationResponse();
            response.setVerified(true);
            response.setMessage("Face ID enregistré avec succès");
            response.setUsername(user.getUsername());
            response.setConfidence(100.0);

            return response;

        } catch (Exception e) {
            System.err.println("Erreur dans registerFace: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'enregistrement: " + e.getMessage());
        }
    }
    // Autres méthodes...
    public List<UserFaceStatus> getAllFaceStatuses() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .filter(user -> user.getFaceIdEnabled() != null && user.getFaceIdEnabled())
                .map(user -> new UserFaceStatus(user.getUsername(), user.getFaceIdEnabled()))
                .collect(Collectors.toList());
    }

    public boolean isFaceIdEnabled(String username) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("Utilisateur non trouvé"));
        return user.getFaceIdEnabled();
    }

    @Transactional
    public void disableFaceId(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setFaceIdEnabled(false);
        userRepository.save(user);
    }
}