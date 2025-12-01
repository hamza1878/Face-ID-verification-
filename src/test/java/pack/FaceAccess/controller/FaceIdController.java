package pack.FaceAccess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pack.FaceAccess.dto.*;
import pack.FaceAccess.service.FaceIdService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/faceid")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class FaceIdController {

    private final FaceIdService faceIdService;

    public FaceIdController(FaceIdService faceIdService) {
        this.faceIdService = faceIdService;
    }

    @PostMapping("/register")
    public ResponseEntity<FaceVerificationResponse> registerFace(@RequestBody FaceRegistrationRequest request) {
        try {
            FaceVerificationResponse response = faceIdService.registerFace(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            FaceVerificationResponse errorResponse = new FaceVerificationResponse();
            errorResponse.setVerified(false);
            errorResponse.setMessage("Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyFace(@RequestBody FaceVerificationRequest request) {
        try {
            FaceVerificationResponse response = faceIdService.verifyFace(request);

            if (response.isVerified()) {
                Map<String, Object> successResponse = new HashMap<>();
                successResponse.put("verified", true);
                successResponse.put("username", response.getUsername());
                successResponse.put("confidence", response.getConfidence());
                successResponse.put("message", response.getMessage());
                return ResponseEntity.ok(successResponse);
            } else {
                Map<String, Object> failResponse = new HashMap<>();
                failResponse.put("verified", false);
                failResponse.put("message", response.getMessage());
                failResponse.put("confidence", response.getConfidence());
                return ResponseEntity.ok(failResponse);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("verified", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserFaceStatus>> getAllFaceStatuses() {
        try {
            List<UserFaceStatus> allStatuses = faceIdService.getAllFaceStatuses();
            return ResponseEntity.ok(allStatuses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/status/{username}")
    public ResponseEntity<?> getFaceIdStatus(@PathVariable String username) {
        try {
            boolean enabled = faceIdService.isFaceIdEnabled(username);
            return ResponseEntity.ok(Map.of("username", username, "faceIdEnabled", enabled));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/disable/{username}")
    public ResponseEntity<?> disableFaceId(@PathVariable String username) {
        try {
            faceIdService.disableFaceId(username);
            return ResponseEntity.ok(Map.of("message", "Face ID désactivé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}