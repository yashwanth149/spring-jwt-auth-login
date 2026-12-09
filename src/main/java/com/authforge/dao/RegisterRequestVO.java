package com.authforge.dao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder 
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestVO {
	
	private String firstName;

	private String lastName;

	private String mail;

	private String password;

}
