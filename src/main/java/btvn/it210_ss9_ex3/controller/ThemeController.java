package btvn.it210_ss9_ex3.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.Cookie; // Dùng jakarta.servlet.http.Cookie nếu xài Spring 6+
import javax.servlet.http.HttpServletResponse;

@Controller
public class ThemeController {

    // API 1: Thiết lập và gửi cấu hình giao diện về Client
    @PostMapping("/change-theme")
    public String changeTheme(@RequestParam("themeMode") String themeMode,
                              HttpServletResponse response) {

        // 1. Khởi tạo Cookie với tên "user_theme" và giá trị từ form (light/dark)
        Cookie themeCookie = new Cookie("user_theme", themeMode);

        // 2. Đảm bảo cấu hình đúng thời hạn sống là 30 ngày (tính bằng giây)
        // 30 ngày * 24 giờ * 60 phút * 60 giây
        themeCookie.setMaxAge(30 * 24 * 60 * 60);

        // 3. Bật cờ chống XSS - Cực kỳ quan trọng để chặn JavaScript đọc trộm
        themeCookie.setHttpOnly(true);

        // Cấu hình Path để cookie có hiệu lực trên toàn bộ trang web
        themeCookie.setPath("/");

        // 4. Đính kèm Cookie vào Response để gửi về cho trình duyệt lưu lại
        response.addCookie(themeCookie);

        // Chuyển hướng người dùng về trang chủ sau khi đổi giao diện
        return "redirect:/";
    }

    // API 2: Hiển thị trang chủ an toàn
    @GetMapping("/")
    public String homePage(
            // Áp dụng bài học trước: dùng defaultValue để không bị lỗi 400 ở lần truy cập đầu tiên (chưa có cookie)
            @CookieValue(value = "user_theme", defaultValue = "light") String currentTheme,
            Model model) {

        // Trích xuất thiết lập giao diện và đưa vào Model
        model.addAttribute("theme", currentTheme);

        // Chuyển tới View (Thymeleaf/JSP). View sẽ dựa vào biến ${theme} để áp dụng class CSS tương ứng
        return "home-page";
    }
}
