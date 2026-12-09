package com.authforge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/test")
@RequiredArgsConstructor
public class TestController {

	@GetMapping("/")
	public ResponseEntity<String> testMethod() {
		return ResponseEntity.ok("JWT AUTH IMPLEMENTATION IS SUCCESSFULLY IMPLEMENTED...");
	}

}
