package models;

import java.util.List;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Tự động tạo getters, setters, toString, equals, và hashCode
@NoArgsConstructor // Tự động tạo constructor không tham số
@AllArgsConstructor // Tự động tạo constructor có tất cả các tham số
@Entity
@Table(name = "Categories")
public class Category {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    // Một danh mục có nhiều áo (Optional: giúp lấy list áo từ danh mục dễ hơn)
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    
    private List<Shirt> shirts;
}