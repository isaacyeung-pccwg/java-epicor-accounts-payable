package com.pccwglobal.epicor.proxy.filter;

//import com.pccwglobal.insight.ec.util.JwtValidator;
import com.pccwglobal.epicor.proxy.service.AuthorizationService;
/*import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.pccw.insight2.jwt.common.JwtConstant;*/

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;
//import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpHeaders;
import org.apache.commons.lang3.StringUtils;

@Component
public class RequestFilter extends OncePerRequestFilter {
	
	private final Logger logger = LoggerFactory.getLogger(RequestFilter.class);
	
	//final JwtValidator jwtValidator;
	final AuthorizationService authorizationService;	
	
	public RequestFilter(AuthorizationService authorizationService) {
		this.authorizationService = authorizationService;
	}
  
	@Override
	protected void doFilterInternal(
	      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
	      throws IOException, ServletException {
	    //HttpServletRequest request = (HttpServletRequest) servletRequest;
	    //HttpServletResponse response = (HttpServletResponse) servletResponse;
		//RequestWrapper resWrapper = new RequestWrapper(response);
	    //RequestWrapper reqWrapper = new RequestWrapper(request);
	
	    String url = request.getRequestURI();
	    String method = request.getMethod();
	    //String authorization = request.getHeader("authorization");
	    logger.debug("AP Request : {}, {}", url, method);
	    
	    String token = extractJWT(request);
	    //String username = null;
	    	    
	    if ( token != null ) {
	    	//DecodedJWT jwt = jwtValidator.validate(token);
		    logger.info("AP call to TYK");
		    try {
		    	authorizationService.isAuthorized(method, url, token);
		    } catch (HttpClientErrorException.Unauthorized ex ) {
	        	logger.error("Epicor AP Unauthorized! Status: {}, Body: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
	        	response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "USER IS NOT AUTHORIZATION TO CALl THE API");
	        	return;
	    	} catch (Exception e) {
	    		logger.error("Epicor AP Authorization Error : {}", e.getMessage());
	    		response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Authorization service error");
	    	    return;
	    	}
		    filterChain.doFilter(request, response); 

	    } else {
	    	logger.info("AP call to WSO2");
	    	filterChain.doFilter(request, response);
	    }
	}
  
    public String extractJWT(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isNotBlank(bearerToken) && StringUtils.startsWith(bearerToken,"Bearer")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    
}
