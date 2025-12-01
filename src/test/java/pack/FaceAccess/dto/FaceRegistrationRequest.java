package pack.FaceAccess.dto;

import lombok.Data;

@Data
public class FaceRegistrationRequest {
    private String username;
    private String email;

    public String getFaceImageBase64() {
        return faceImageBase64;
    }

    public void setFaceImageBase64(String faceImageBase64) {
        this.faceImageBase64 = faceImageBase64;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    private String faceImageBase64; // Image encodée en Base64
}