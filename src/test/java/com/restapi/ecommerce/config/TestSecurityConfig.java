package com.restapi.ecommerce.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Profile(Profiles.NO_AUTH)
public class TestSecurityConfig {
    /**
	 * Set securityFilterChain and return it
	 *
	 * @param http
	 * @return
	 */
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
		httpSecurity.csrf(csrf -> csrf.disable())
		    .authorizeHttpRequests(auth ->
	            auth.anyRequest().permitAll());
		return httpSecurity.build();
	}
}
