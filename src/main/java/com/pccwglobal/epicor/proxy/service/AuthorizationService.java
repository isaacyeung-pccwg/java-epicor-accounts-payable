package com.pccwglobal.epicor.proxy.service;

public interface AuthorizationService {
    boolean isAuthorized(String method, String uri, String userId) throws Exception;
}
