package bookstore;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
class SecurityConfiguration {

    @Bean
    SecurityFilterChain bookStoreSecurity(HttpSecurity http) throws Exception {
        return http
                // Kế thừa cấu hình bảo mật chuẩn của Salespoint
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2-console/**").permitAll() // Cho phép vào xem DB H2
                        .requestMatchers("/admin/**").hasRole("BOSS")
                        .requestMatchers("/orders/**").authenticated()
                        .anyRequest().permitAll()
                )
                .formLogin(login -> login
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                )
                // Cho phép H2 Console hiển thị trong frame.
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .build();
    }
}
