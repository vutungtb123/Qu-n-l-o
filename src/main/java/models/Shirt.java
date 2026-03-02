package models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Shirts")
public class Shirt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private Double price;

    @Column(name = "description")
    private String description;

    @Column(name = "stock")
    private int stock;

    // --- CÁC TRƯỜNG MỚI THÊM ---
    @Column(name = "view_count")
    private int viewCount = 0; // Mặc định 0

    @Column(name = "total_likes")
    private int totalLikes = 0; // Mặc định 0

    @Column(name = "total_dislikes")
    private int totalDislikes = 0; // Mặc định 0
    // ----------------------------

    // Liên kết với Category (Many-to-One)
    @ManyToOne
    @JoinColumn(name = "category_id")
    
    private Category category;

    // Liên kết ảnh (One-to-Many)
    // fetch = EAGER: Để khi lấy Shirt thì lấy luôn List ảnh
    @OneToMany(mappedBy = "shirt", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    
    private List<ShirtImage> images;
}