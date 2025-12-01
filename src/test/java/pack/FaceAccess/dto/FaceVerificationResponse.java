package pack.FaceAccess.dto;

import lombok.Data;

@Data
public class FaceVerificationResponse {
    private boolean verified;
    private String message;
    private double confidence;
    private String username;

    // Constructeurs
    public FaceVerificationResponse() {}

    public FaceVerificationResponse(boolean verified, String message) {
        this.verified = verified;
        this.message = message;
    }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}