package com.authforge.filter;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.authforge.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JWTAuthenticationFilter extends OncePerRequestFilter {

	private final UserDetailsService userDetailsService;

	private final JwtService jwtService;

	private final HandlerExceptionResolver handlerExceptionResolver;

	public JWTAuthenticationFilter(UserDetailsService userDetailsService, JwtService jwtService,
			HandlerExceptionResolver handlerExceptionResolver) {
		this.userDetailsService = userDetailsService;
		this.jwtService = jwtService;
		this.handlerExceptionResolver = handlerExceptionResolver;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");
		final String jwt;

		if (authHeader == null || !authHeader.startsWith("Bearer")) {
			log.info("Request with no Bearer...");
			filterChain.doFilter(request, response);
			return;
		}

		try {

			jwt = authHeader.substring(7);
			final String userName = jwtService.extractUserName(jwt);

			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

			if (userName != null && authentication == null) {
				UserDetails userDetails = this.userDetailsService.loadUserByUsername(userName);

				if (jwtService.isTokenValid(jwt, userDetails)) {
					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,
							null, userDetails.getAuthorities());

					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}

			}

			filterChain.doFilter(request, response);

		} catch (Exception ex) {
			handlerExceptionResolver.resolveException(request, response, null, ex);
		}

	}

}
