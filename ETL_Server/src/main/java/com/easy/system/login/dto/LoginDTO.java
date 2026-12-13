package com.easy.system.login.dto;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;

import org.hibernate.validator.constraints.Length;

public class LoginDTO implements Serializable {
	
	private static final long serialVersionUID = -5421649635402344274L;
	private String userName;
	private String passWord;
	private String captchaVerification;

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getPassWord() {
		return passWord;
	}

	public void setPassWord(String passWord) {
		this.passWord = passWord;
	}

	public String getCaptchaVerification() {
		return captchaVerification;
	}

	public void setCaptchaVerification(String captchaVerification) {
		this.captchaVerification = captchaVerification;
	}
}

