package com.pccwglobal.epicor.proxy.epicor.client;

import com.google.api.client.util.Charsets;
import com.google.common.io.ByteSource;
import com.pccwglobal.epicor.proxy.exception.BadRequestException;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.exception.UnauthroizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;

@Component
public class RestTemplateResponseErrorHandler implements ResponseErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(RestTemplateResponseErrorHandler.class);

    @Override
    public boolean hasError(ClientHttpResponse httpResponse)
            throws IOException {
        return (
                httpResponse.getStatusCode().series() == HttpStatus.Series.CLIENT_ERROR
                        || httpResponse.getStatusCode().series() == HttpStatus.Series.SERVER_ERROR);
    }

    @Override
    public void handleError(ClientHttpResponse httpResponse)
            throws IOException {
        log.error("api response:\n {}", responseBodyToString(httpResponse));

        if (httpResponse.getStatusCode() == HttpStatus.NOT_FOUND) {
            throw new NotFoundException();
        } else if(httpResponse.getStatusCode() == HttpStatus.BAD_REQUEST) {
            throw new BadRequestException();
        } else if(httpResponse.getStatusCode() == HttpStatus.FORBIDDEN) {
            throw new UnauthroizedException();
        } else if(httpResponse.getStatusCode() == HttpStatus.UNAUTHORIZED) {
        	log.error("UnAuthorized Exception : ", httpResponse.getBody());
        	log.error("UnAuthorized Exception : ", httpResponse.getBody().toString());
            throw new UnauthroizedException();
        }

        throw new ResponseStatusException(httpResponse.getStatusCode());
    }

    private String responseBodyToString(ClientHttpResponse httpResponse) throws IOException {
        ByteSource byteSource = new ByteSource() {
            @Override
            public InputStream openStream() throws IOException {
                return httpResponse.getBody();
            }
        };

        return byteSource.asCharSource(Charsets.UTF_8).read();
    }
}
