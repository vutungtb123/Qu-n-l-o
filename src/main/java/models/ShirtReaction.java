package models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ShirtReactions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "shirt_id"}) // Đảm bảo 1 user chỉ reaction 1 lần/áo
})
public class ShirtReaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Liên kết với User (Ai reaction?)
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Liên kết với Shirt (Reaction áo nào?)
    @ManyToOne
    @JoinColumn(name = "shirt_id", nullable = false)
    private Shirt shirt;

    // Lưu "LIKE" hoặc "DISLIKE"
    @Column(name = "reaction_type", length = 10, nullable = false)
    private String reactionType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Tự động gán ngày giờ hiện tại trước khi lưu
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}