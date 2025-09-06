package kdquiz.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // /Img 경로로 접근 시 /kdquiz-back-main/Img 디렉토리의 파일을 서빙
        registry.addResourceHandler("/Img/**")
                .addResourceLocations("file:Img/");
    }
}
