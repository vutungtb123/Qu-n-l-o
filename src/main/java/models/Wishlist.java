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
@Table(name = "Wishlists", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "shirt_id"}) // Đảm bảo 1 user chỉ thích 1 áo 1 lần
})
public class Wishlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Liên kết với User (Ai thích?)
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Liên kết với Shirt (Thích áo nào?)
    @ManyToOne
    @JoinColumn(name = "shirt_id", nullable = false)
    private Shirt shirt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Tự động gán ngày giờ hiện tại trước khi lưu vào DB
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}