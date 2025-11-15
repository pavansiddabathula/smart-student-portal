package com.techcode.studentmgmt.service;

import com.techcode.studentmgmt.dto.requestdto.LoginRequest;
import com.techcode.studentmgmt.dto.responsedto.LoginResponse;

public interface AuthService {
	  LoginResponse loginStudent(LoginRequest request);
	    LoginResponse loginAdmin(LoginRequest request);
}
