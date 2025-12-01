package pack.FaceAccess.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    public String username;

    @Column(nullable = false)
    public String email;

    @Lob
    @Column(columnDefinition = "BLOB")
    public byte[] faceData; // Données encodées du visage

    public LocalDateTime registeredAt;
    public LocalDateTime lastVerifiedAt;
    public Boolean faceIdEnabled ;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }



    public LocalDateTime getLastVerifiedAt() {
        return lastVerifiedAt;
    }

    public void setLastVerifiedAt(LocalDateTime lastVerifiedAt) {
        this.lastVerifiedAt = lastVerifiedAt;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public byte[] getFaceData() {
        return faceData;
    }

    public void setFaceData(byte[] faceData) {
        this.faceData = faceData;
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
    @Column(name = "face_id_enabled")
    public boolean isFaceIdEnabled() {
        return faceIdEnabled;
    }

    public void setFaceIdEnabled(boolean faceIdEnabled) {
        this.faceIdEnabled = faceIdEnabled;
    }
    public Boolean getFaceIdEnabled() {
        return faceIdEnabled;
    }

    public void setFaceIdEnabled(Boolean faceIdEnabled) {
        this.faceIdEnabled = faceIdEnabled;
    }

}
