package fr.utcapitole.demo.gui.cucumber;

import fr.utcapitole.demo.entities.User;
import fr.utcapitole.demo.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    /**
     * Chain 1: TEST/UTILITY API – allow everything under /api/** and DISABLE CSRF there.
     * This is what Cucumber's Context.before() calls (DELETE/POST without auth).
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        http
                .antMatcher("/api/**")
                .authorizeRequests()
                .anyRequest().permitAll()
                .and()
                .csrf().disable(); // disable CSRF for /api/**
        return http.build();
    }


    /**
     * Chain 2: App pages – require login for everything else (including "/"),
     * but allow static assets and H2 console. Keep default formLogin/logout.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain appChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                .antMatchers("/css/**", "/js/**", "/images/**", "/h2-console/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .and()
                .logout()
                .logoutSuccessUrl("/login")  // 👈 redirect exactly to /login (no ?logout)
                .permitAll()

                .and()
                .headers().frameOptions().sameOrigin()
                .and()
                .csrf().ignoringAntMatchers("/h2-console/**");
        return http.build();
    }


    // ---- keep your user seeding (recommend ROLE_ prefix) ----
    @Bean
    public User doo(PasswordEncoder encoder, UserRepository userRepository) {
        return userRepository.save(createUser(
                "john_doe",
                encoder.encode("foo"),
                "ROLE_USER"
        ));
    }

    @Bean
    public User api(PasswordEncoder encoder, UserRepository userRepository) {
        return userRepository.save(createUser(
                "api",
                encoder.encode("api"),
                "ROLE_API"
        ));
    }

    private User createUser(String username, String encodedPassword, String roles) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encodedPassword);
        u.setRoles(roles); // comma-separated if multiple
        return u;
    }
}
