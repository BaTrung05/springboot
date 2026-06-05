package com.savora.datdoan.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {

	@Override
	public void modifyHandshake(ServerEndpointConfig config,
	                            HandshakeRequest request,
	                            HandshakeResponse response) {
	    HttpSession httpSession = (HttpSession) request.getHttpSession();
	    System.out.println("=== modifyHandshake httpSession=" + httpSession);
	    if (httpSession != null) {
	        Object tk = httpSession.getAttribute("taikhoan");
	        System.out.println("=== taikhoan=" + tk);
	        config.getUserProperties().put("httpSession", httpSession);
	    }
	}

    public static HttpSession getHttpSession(EndpointConfig config) {
        return (HttpSession) config.getUserProperties().get("httpSession");
    }
}