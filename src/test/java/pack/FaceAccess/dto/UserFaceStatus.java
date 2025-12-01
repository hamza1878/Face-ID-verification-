package pack.FaceAccess.dto;

public class UserFaceStatus {
    private String username;
    private boolean faceIdEnabled;

    public UserFaceStatus() {}

    public UserFaceStatus(String username, boolean faceIdEnabled) {
        this.username = username;
        this.faceIdEnabled = faceIdEnabled;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isFaceIdEnabled() {
        return faceIdEnabled;
    }

    public void setFaceIdEnabled(boolean faceIdEnabled) {
        this.faceIdEnabled = faceIdEnabled;
    }
}