package com.authforge.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.authforge.dao.AuthenticationRequestVO;
import com.authforge.dao.AuthenticationResponseVO;
import com.authforge.dao.RegisterRequestVO;
import com.authforge.entity.UserVO;
import com.authforge.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	public AuthenticationResponseVO register(RegisterRequestVO userDetails) {

		UserVO user = UserVO.builder().firstName(userDetails.getFirstName()).lastName(userDetails.getLastName())
				.mail(userDetails.getMail()).password(passwordEncoder.encode(userDetails.getPassword())).build();

		userRepository.save(user);

		String token = jwtService.generateToken(user);
		return AuthenticationResponseVO.builder().token(token).build();

	}

	public AuthenticationResponseVO authenticate(AuthenticationRequestVO request) {

		try {
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getMail(), request.getPassword()));
		} catch (UsernameNotFoundException ex) {
			log.error("Exception while authenticatingthe user...with ex:{}", ex);
			throw ex;
		}

		UserVO user = userRepository.findByMail(request.getMail())
				.orElseThrow(() -> new UsernameNotFoundException("User not found for the provided credentials"));
		String token = jwtService.generateToken(user);

		return AuthenticationResponseVO.builder().token(token).build();

	}

}
