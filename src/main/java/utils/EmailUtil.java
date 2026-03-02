package utils;

import java.util.Properties;
import java.util.Random;
import jakarta.mail.*;
import jakarta.mail.internet.*;
// QUAN TRỌNG: Phải có 3 import này để xử lý ảnh
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;

public class EmailUtil {
    
    // 1. Cấu hình Email
    private static final String FROM_EMAIL = "vutungtb2007@gmail.com"; 
    // Mật khẩu ứng dụng của bạn (Nhớ giữ bí mật)
    private static final String PASSWORD = "xqrt neqn maag qyec"; 

    // 2. Hàm tạo mã OTP ngẫu nhiên 6 số
    public static String generateOTP() {
        Random random = new Random();
        int number = random.nextInt(999999);
        return String.format("%06d", number);
    }

    // 3. Hàm cấu hình Session (Dùng chung cho cả 2 hàm gửi mail)
    private static Session getEmailSession() {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); 
        props.put("mail.smtp.port", "587"); 
        props.put("mail.smtp.auth", "true"); 
        props.put("mail.smtp.starttls.enable", "true"); 
        props.put("mail.smtp.localhost", "localhost");
        // props.put("mail.debug", "true"); // Bật lên nếu muốn xem lỗi

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, PASSWORD);
            }
        });
    }

    // ---------------------------------------------------------
    // HÀM 4: Gửi Email thường (Dùng cho OTP, Quên mật khẩu)
    // ---------------------------------------------------------
    public static void sendEmail(String toEmail, String subject, String body) {
        try {
            Session session = getEmailSession();
            MimeMessage msg = new MimeMessage(session);
            
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.setFrom(new InternetAddress(FROM_EMAIL, "AoManager Shop"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));
            msg.setSubject(subject, "UTF-8");
            msg.setContent(body, "text/html; charset=UTF-8");
            msg.setSentDate(new java.util.Date());

            Transport.send(msg);
            System.out.println("Gửi email OTP thành công đến: " + toEmail);
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Gửi email thất bại!");
        }
    }

    // ---------------------------------------------------------
    // HÀM 5: Gửi Email CÓ ẢNH (Dùng cho Chia sẻ sản phẩm)
    // ---------------------------------------------------------
    public static void sendEmailWithImage(String toEmail, String subject, String bodyHtml, String imagePath) {
        try {
            Session session = getEmailSession();
            MimeMessage msg = new MimeMessage(session);

            msg.setFrom(new InternetAddress(FROM_EMAIL, "AoManager Shop"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject(subject, "UTF-8");

            // Tạo container chứa các phần của email (Multipart)
            MimeMultipart multipart = new MimeMultipart("related");

            // Phần 1: Nội dung HTML
            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(bodyHtml, "text/html; charset=UTF-8");
            multipart.addBodyPart(messageBodyPart);

            // Phần 2: Hình ảnh (Nếu đường dẫn ảnh tồn tại)
            if (imagePath != null && !imagePath.isEmpty()) {
                messageBodyPart = new MimeBodyPart();
                DataSource fds = new FileDataSource(imagePath); // Đọc file từ ổ cứng
                messageBodyPart.setDataHandler(new DataHandler(fds));
                messageBodyPart.setHeader("Content-ID", "<productImage>"); // ID này khớp với src='cid:productImage'
                messageBodyPart.setFileName(fds.getName());
                multipart.addBodyPart(messageBodyPart);
            }

            // Gộp tất cả vào email
            msg.setContent(multipart);
            
            Transport.send(msg);
            System.out.println("Gửi email chia sẻ (kèm ảnh) thành công đến: " + toEmail);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Lỗi gửi email kèm ảnh: " + e.getMessage());
        }
    }
}