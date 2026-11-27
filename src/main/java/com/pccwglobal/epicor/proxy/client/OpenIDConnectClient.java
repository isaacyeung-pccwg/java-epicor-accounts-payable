package com.pccwglobal.epicor.proxy.client;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pccwglobal.epicor.proxy.util.CommonUtil;

public class OpenIDConnectClient {

	private static final Logger logger = LoggerFactory.getLogger(OpenIDConnectClient.class);
	
  private ObjectMapper objectMapper = new ObjectMapper();

  private String tokenUrl;
  private String clientId;
  private String clientSecret;
  private String audience;
  private String personUuid;

  private String currAccessToken;
  private String currRefreshToken;

  final Long expBuff = 5000L;

  private RestTemplate restTemplate = new RestTemplate();

  public OpenIDConnectClient(String tokenUrl, String clientId, String clientSecret) {
	    this(tokenUrl, clientId, clientSecret, null, null);
	  }
  
  public OpenIDConnectClient(
      String tokenUrl, String clientId, String clientSecret, String audience) {
	  this(tokenUrl, clientId, clientSecret, audience, null);
  }
  
  public OpenIDConnectClient(
	      String tokenUrl, String clientId, String clientSecret, String audience, String personUuid) {
	    this.tokenUrl = tokenUrl;
	    this.clientId = clientId;
	    this.clientSecret = clientSecret;
	    this.audience = audience;
	    this.personUuid = personUuid;
	  }



  public String getAccessToken() throws RestClientException {
    try {
      // Use current access token if not yet expired
      if (StringUtils.isNotBlank(currAccessToken)) {
        String[] splitStr = currAccessToken.split("\\.");
        if (splitStr.length > 1) {
          JwtBody bpJwtBody =
              new ObjectMapper().readValue(CommonUtil.base64decode(splitStr[1]), JwtBody.class);
          if ((System.currentTimeMillis() + expBuff) < (bpJwtBody.getExp() * 1000)) {
            logger.debug("OpenIDConnectClient::use existing access token");
            return currAccessToken;

          } else {
            // Current access token expired, try use refresh token
            if (StringUtils.isNotBlank(currRefreshToken)) {
              String[] splitRefreshToken = currRefreshToken.split("\\.");
              if (splitStr.length > 1) {
                JwtBody refreshTokenBody =
                    new ObjectMapper()
                        .readValue(CommonUtil.base64decode(splitRefreshToken[1]), JwtBody.class);
                if ((System.currentTimeMillis() + expBuff) < (refreshTokenBody.getExp() * 1000)) {
                  logger.debug(
                      "OpenIDConnectClient::use existing refresh token to get new access token");

                  try {
                    JWT bearerToken = this.refreshToken();
                    currAccessToken = bearerToken.getAccessToken();
                    currRefreshToken = bearerToken.getRefreshToken();
                  } catch (Exception e) {
                    logger.error("getRefreshToken::HttpClientErrorException::" + e.getMessage());
                  }
                }
              }
            }
          }
        }
      }

      JWT bearerToken = this.auth();
      logger.debug(bearerToken.toString());
      currAccessToken = bearerToken.getAccessToken();
      currRefreshToken = bearerToken.getRefreshToken();

    } catch (HttpClientErrorException e) {
      logger.error("getAccessToken::HttpClientErrorException::" + e.getMessage());
      throw e;
    } catch (JsonProcessingException e) {
      logger.error("getAccessToken::JsonProcessingException::" + e.getMessage());

      JWT bearerToken = this.auth();
      logger.debug(bearerToken.toString());
      currAccessToken = bearerToken.getAccessToken();
    }
    return currAccessToken;
  }

  private JWT auth() throws RestClientException {
    logger.debug("Auth::tokenUrl::" + tokenUrl);
    MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
    map.add("grant_type", "client_credentials");
    map.add("client_id", clientId);
    map.add("client_secret", clientSecret);
    if (!CommonUtil.isEmpty(audience)) {
      map.add("audience", audience);
    }
    if (!CommonUtil.isEmpty(personUuid)) {
        map.add("personUuid", personUuid);
      }
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    headers.set("User-Agent", "Application");
    HttpEntity<MultiValueMap<String, String>> entityReq =
        new HttpEntity<MultiValueMap<String, String>>(map, headers);
    ResponseEntity<JWT> resp =
        restTemplate.exchange(tokenUrl, HttpMethod.POST, entityReq, JWT.class);
    if (null != resp) {
      return resp.getBody();
    }

    return null;
  }

  private JWT refreshToken() {
    logger.info("OpenIDConnectClient::refreshToken");
    MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
    map.add("grant_type", "refresh_token");
    map.add("refresh_token", currRefreshToken);
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    HttpEntity<MultiValueMap<String, String>> entityReq =
        new HttpEntity<MultiValueMap<String, String>>(map, headers);
    return restTemplate.postForObject(tokenUrl, entityReq, JWT.class);
  }

  public String getTokenUrl() {
    return tokenUrl;
  }

  public void setTokenUrl(String tokenUrl) {
    this.tokenUrl = tokenUrl;
  }

  public String getClientId() {
    return clientId;
  }

  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  public String getClientSecret() {
    return clientSecret;
  }

  public void setClientSecret(String clientSecret) {
    this.clientSecret = clientSecret;
  }
  
  public String getAudience() {
    return audience;
  }

  public void setAudience(String audience) {
    this.audience = audience;
  }
  
  public String getPersonUuid() {
    return personUuid;
  }

  public void setPersonUuid(String personUuid) {
    this.personUuid = personUuid;
  }	  
}
