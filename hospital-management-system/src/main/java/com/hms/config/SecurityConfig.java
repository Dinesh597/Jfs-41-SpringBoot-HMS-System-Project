
package com.hms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.hms.service.UserService;

@Configuration
public class SecurityConfig {

	@Bean
	public DaoAuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {

		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userService);

		provider.setPasswordEncoder(passwordEncoder);

		return provider;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, DaoAuthenticationProvider authenticationProvider)
			throws Exception {

		http.authenticationProvider(authenticationProvider)

				// Role-based access restrictions
				.authorizeHttpRequests(auth -> auth

						.requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()

						.requestMatchers("/admin/**").hasRole("ADMIN")

						.requestMatchers("/doctor/**").hasRole("DOCTOR")

						.requestMatchers("/receptionist/**").hasRole("RECEPTIONIST")

						.requestMatchers("/patient/**").hasRole("PATIENT")

						.anyRequest().authenticated())

				// Login configuration
				.formLogin(form -> form

						.loginPage("/login")

						.loginProcessingUrl("/login")

						.successHandler((request, response, authentication) -> {

							String role = authentication.getAuthorities().iterator().next().getAuthority();

							String contextPath = request.getContextPath();

							switch (role) {

							case "ROLE_ADMIN":
								response.sendRedirect(contextPath + "/admin/dashboard");
								break;

							case "ROLE_DOCTOR":
								response.sendRedirect(contextPath + "/doctor/dashboard");
								break;

							case "ROLE_RECEPTIONIST":
								response.sendRedirect(contextPath + "/receptionist/dashboard");
								break;

							case "ROLE_PATIENT":
								response.sendRedirect(contextPath + "/patient/dashboard");
								break;

							default:
								response.sendRedirect(contextPath + "/login?error=true");
							}
						})

						.failureUrl("/login?error=true")

						.permitAll())

				// Prevent unauthorized dashboard access
				.exceptionHandling(exception -> exception.accessDeniedPage("/access-denied"))

				// Logout configuration
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll());

		return http.build();
	}
}
