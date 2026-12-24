package com.edu.lab.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;
import java.util.Locale;

// #region [SỔ TAY I18N - Bấm mũi tên bên trái để đóng/mở chi tiết]
// FLOW: Luồng chạy I18n: LocaleChangeInterceptor bắt ?lang=en -> gọi CookieLocaleResolver lưu Cookie -> ReloadableResourceBundleMessageSource mở file .properties -> Thymeleaf dịch #{...}.
// NOTE: WebMvcConfigurer -> Chỉ implements khi muốn can thiệp luồng Spring MVC (gắn Interceptor, CORS...). Các config chỉ tạo Bean (như PasswordConfig) thì KHÔNG cần.
// WARN: Tên Bean "messageSource" và "localeResolver" là BẮT BUỘC. Spring/Thymeleaf tự tìm đúng 2 tên này trong Container; đặt tên khác sẽ lỗi không dịch được.
// #endregion

@Configuration
public class I18nConfig implements WebMvcConfigurer {

    // NOTE: Bean 1 - Nguồn từ điển dịch thuật (Reloadable tự nạp lại file .properties khi sửa mà không cần restart app).
    @Bean("messageSource")
    public MessageSource getMessageSource() {
        ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();
        //NOTE: ReloadableResourceBundleMessageSource: Là class của Spring dùng để đọc các file từ điển .properties (và có thể tự nạp lại nội dung nếu file thay đổi mà không cần khởi động lại toàn bộ app, khác với bản thường ResourceBundleMessageSource).
        // NOTE: "classpath:" trỏ vào src/main/resources/. Tiền tố "i18n/messages" tự ghép thêm _vi.properties hoặc _en.properties tùy ngôn ngữ.
        ms.setBasenames("classpath:i18n/messages");
        ms.setDefaultEncoding("UTF-8");
        return ms;
    }

    // NOTE: Bean 2 - Quản lý ngôn ngữ qua Cookie (tự động đọc Cookie "lang" mỗi request để set Locale và tự ghi Cookie mới khi đổi ngôn ngữ, không cần code thủ công new Cookie).
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.of("vi"));
        resolver.setCookieMaxAge(Duration.ofDays(30));
        return resolver;
    }

    // FLOW: Interceptor chỉ kiểm tra Query String sau dấu ? (vd: ?lang=en). Nếu không có -> bỏ qua. Nếu có -> báo CookieLocaleResolver đổi ngôn ngữ rồi vẫn cho request chạy tiếp vào Controller.
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        registry.addInterceptor(interceptor);
    }
}
