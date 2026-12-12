package com.restapi.ecommerce.auth.controller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restapi.ecommerce.auth.entity.RefreshToken;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.auth.entity.requet.LoginRequest;
import com.restapi.ecommerce.auth.entity.requet.SignUpRequest;
import com.restapi.ecommerce.auth.entity.response.MessageResponse;
import com.restapi.ecommerce.auth.entity.response.UserInfoResponse;
import com.restapi.ecommerce.auth.jwt.JwtUtils;
import com.restapi.ecommerce.auth.repository.UserRepository;
import com.restapi.ecommerce.auth.service.RefreshTokenServiceImpl;
import com.restapi.ecommerce.auth.service.UserDetailsImpl;
import com.restapi.ecommerce.auth.service.UserDetailsServiceImpl;
import com.restapi.ecommerce.enums.AppRole;
import com.restapi.ecommerce.exceptions.ResourceNotFoundException;
import com.restapi.ecommerce.role.entity.Role;
import com.restapi.ecommerce.role.repository.RoleRepository;
import com.restapi.ecommerce.utils.AuthUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controller that handles reguests for logging in/out,
 * registering users and refreshing JWT token
 * 
 * @author reikoyazaki
 *
 */
@RequestMapping("/api")
@RestController
public class AuthController {
	@Autowired
	JwtUtils jwtUtils;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	AuthUtil authUtil;

	@Autowired
	UserRepository userRepository;

	@Autowired
	RoleRepository roleRepository;

	@Autowired
	RefreshTokenServiceImpl refreshTokenService;

	@Autowired
	UserDetailsServiceImpl userDetailsService;

	@Autowired
	PasswordEncoder encoder;

	@Value("${auth.controller.msg001}")
	private String msg001;

	@Value("${auth.controller.msg002}")
	private String msg002;

	@Value("${auth.controller.msg003}")
	private String msg003;

	@Value("${auth.controller.msg004}")
	private String msg004;

	@Value("${auth.controller.msg005}")
	private String msg005;

	@Value("${auth.controller.msg006}")
	private String msg006;

	@Value("${auth.controller.msg007}")
	private String msg007;

	@Value("${auth.controller.msg008}")
	private String msg008;

	/**
	 * Authenticate user with username and password,
	 * generate a jwt Cookie from user details,
	 * generate a refresh token,
	 * set jwt cookie and refresh cookie to the header
	 * and return user details
	 *
	 * @param loginReq
	 * @return
	 */
	@PostMapping("/auth/signin")
	public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginReq) {
		Authentication authentication;
		try {
			authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(
							loginReq.getUsername(), loginReq.getPassword()));
		} catch (AuthenticationException exception) {
			Map<String, Object> map = new HashMap<>();
			map.put("message", "Bad credentials");
			map.put("status", false);
			return new ResponseEntity<Object> (map, HttpStatus.NOT_FOUND);
		}
		// set authentication object to the context holder
		SecurityContextHolder.getContext().setAuthentication(authentication);
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
	    ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
		List<String> roles = userDetails.getAuthorities().stream()
				.map(item -> item.getAuthority())
				.collect(Collectors.toList());
		RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());
		ResponseCookie jwtRefreshCookie = jwtUtils.generateJwtRefreshCookie(refreshToken.getRefreshToken());
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
				.header(HttpHeaders.SET_COOKIE, jwtRefreshCookie.toString())
				.body(new UserInfoResponse(userDetails.getId(),
						userDetails.getUsername(), roles));
	}

	/**
	 * Authenticate user with username and password,
	 * generate a jwt Cookie from user details,
	 * generate a refresh token,
	 * set jwt cookie and refresh cookie to the header
	 * and return user details
	 *
	 * @param loginReq
	 * @return
	 */
	@PostMapping("/auth/refreshtoken")
	public ResponseEntity<?> refreshToken(HttpServletRequest request) {
		String refreshToken = jwtUtils.getJwtRefreshFromCookies(request);
		if (!StringUtils.isEmpty(refreshToken)) {
			if (!refreshTokenService.verifyRefreshTokenExp(refreshToken)) {
				System.out.println("refresh 162");
				return ResponseEntity.ok().body(new MessageResponse("Refresh Token has expired."));
				// Message: "Refresh Token has expired."
			}
			RefreshToken token = refreshTokenService.getToken(refreshToken)
					.orElseThrow(() -> new ResourceNotFoundException("Token", "token value", refreshToken));
			ResponseCookie jwtCookie = jwtUtils
					.generateJwtCookie((UserDetailsImpl)userDetailsService
							.loadUserByUsername(token.getUser().getUsername()));
			System.out.println("New JWT " + jwtCookie.toString());
			return ResponseEntity.ok()
					.header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
					.body(new MessageResponse("JWT has been regenerated."));
		}
		return ResponseEntity.badRequest().body(new MessageResponse(msg003));
	}

	/**
	 * Create a new user's account
	 *
	 * @param req
	 * @return
	 */
	@PostMapping("/auth/signup")
	public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest req) {
		if (userRepository.existsByUsername(req.getUsername())) {
			return ResponseEntity.badRequest().body(
					new MessageResponse(msg004)); // Username is already in use.
		}
		if (userRepository.existsByEmail(req.getEmail())) {
			return ResponseEntity.badRequest().body(
					new MessageResponse(msg005)); // Email is already in use.
		}
		User user = new User(req.getUsername(),
				req.getEmail(),
				encoder.encode(req.getPassword()));
		Set<String> strRoles = req.getRoles();
		Set<Role> roles = new HashSet<Role>();
		if (strRoles == null) {
			Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
					.orElseThrow(() -> new RuntimeException(msg006)); // Role is not found.
			roles.add(userRole);
		} else {
			strRoles.forEach(role -> {
				switch(role) {
					case "admin":
						Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
							.orElseThrow(() -> new RuntimeException(msg006)); // Role is not found.
						roles.add(adminRole);
						break;
					case "seller":
						Role sellerRole = roleRepository.findByRoleName(AppRole.ROLE_SELLER)
							.orElseThrow(() -> new RuntimeException(msg006)); // Role is not found.
						roles.add(sellerRole);
						break;
					default:
						Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
							.orElseThrow(() -> new RuntimeException(msg006)); // Role is not found.
						roles.add(userRole);
				}
			});
		}
		user.setRoles(roles);
		userRepository.save(user);
		return ResponseEntity.ok(new MessageResponse(msg007)); // "Your account has been created."
	}

	/**
	 * return the current user's username
	 *
	 * @param authentication
	 * @return
	 */
	@GetMapping("/username")
	public String currentUsername(Authentication authentication) {
		if (authentication != null)
			return authentication.getName();
		else
			return "";
	}

	/**
	 * return the current user's user details object
	 *
	 * @param authentication
	 * @return
	 */
	@GetMapping("/user")
	public ResponseEntity<?> getUserDetails(Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl)authentication.getPrincipal();
		List<String> roles = userDetails.getAuthorities().stream()
				.map(item -> item.getAuthority())
				.collect(Collectors.toList());
		UserInfoResponse resp = new UserInfoResponse(userDetails.getId(),
				userDetails.getUsername(), roles);
		return ResponseEntity.ok().body(resp);
	}

	/**
	 * log out user
	 *
	 * @param authentication
	 * @return
	 */
	@PostMapping("/auth/signout/{id}")
	public ResponseEntity<?> signoutUser(@PathVariable String id) {
		refreshTokenService.deleteToken(Integer.parseInt(id));
		ResponseCookie cleanJwtCookie = jwtUtils.getCleanJwtCookie();
		ResponseCookie cleanJwtRefreshCookie = jwtUtils.getCleanJwtRefreshCookie();
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cleanJwtCookie.toString())
				.header(HttpHeaders.SET_COOKIE, cleanJwtRefreshCookie.toString())
				.body(new MessageResponse(msg008)); // "You've been logged out."
	}
}
