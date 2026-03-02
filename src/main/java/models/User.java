package models;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Tự động tạo getters, setters, toString, equals, và hashCode
@NoArgsConstructor // Tự động tạo constructor không tham số
@AllArgsConstructor // Tự động tạo constructor có tất cả các tham số
@Entity
@Table(name = "Users")
public class User {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "fullname", unique = true, nullable = false)
    private String fullname;

    @Column(name = "role")
    private String role; // "ADMIN" or "CUSTOMER"

    @Column(name = "otp_code")
    private String otpCode;
    
    @Column(name = "is_verified")
    private boolean isVerified;
    
    @Column(name = "otp_expiration")
    private LocalDateTime otpExpiration;
}