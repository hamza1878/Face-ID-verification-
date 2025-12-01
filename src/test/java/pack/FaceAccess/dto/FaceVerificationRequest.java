package pack.FaceAccess.dto;
import lombok.Data;

public class FaceVerificationRequest {
    private String username;
    private String faceImageBase64;
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFaceImageBase64() {
        return faceImageBase64;
    }

    public void setFaceImageBase64(String faceImageBase64) {
        this.faceImageBase64 = faceImageBase64;
    }
}