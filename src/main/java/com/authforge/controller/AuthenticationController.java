package com.authforge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.authforge.dao.AuthenticationRequestVO;
import com.authforge.dao.AuthenticationResponseVO;
import com.authforge.dao.RegisterRequestVO;
import com.authforge.service.AuthenticationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/auth")
@RequiredArgsConstructor 

public class AuthenticationController {

	private final AuthenticationService authenticationService;

	private static final String REGISTER_USER = "register-user";
	private static final String AUTHENTICATE_USER = "authenticate-user";

	@PostMapping(REGISTER_USER)
	public ResponseEntity<AuthenticationResponseVO> registerUser(@RequestBody RegisterRequestVO userDetails) {
		return ResponseEntity.ok(authenticationService.register(userDetails));
	}
	
	@PostMapping(AUTHENTICATE_USER)
	public ResponseEntity<AuthenticationResponseVO> authenticate(@RequestBody AuthenticationRequestVO userDetails) {
		return ResponseEntity.ok(authenticationService.authenticate(userDetails));
	}

}
