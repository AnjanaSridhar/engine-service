package engine.roundup.utils;

import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankException;
import engine.roundup.exception.BankServiceDownException;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static org.apache.http.HttpHeaders.*;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Component
public class ApiCaller {
    private final CloseableHttpClient client;
    private final String accessToken;

    public ApiCaller(@Value("${service.engine.token.access}")String accessToken, CloseableHttpClient closeableHttpClient) {
        this.accessToken = accessToken;
        this.client = closeableHttpClient;
    }

    public String getResource(String url) throws IOException, AuthenticationFailedException, BankServiceDownException, BankException {
        HttpGet get = new HttpGet(url);
        get.setHeaders(createBasicAuthHeaders());
        HttpResponse response = this.client.execute(get);
        return checkIfErrorAndReturnResponse(response);
    }

    public String putResource(String url, String body) throws IOException, AuthenticationFailedException, BankServiceDownException, BankException {
        HttpPut put = new HttpPut(url);
        StringEntity entity = new StringEntity(body);
        entity.setContentType(APPLICATION_JSON_VALUE);
        put.setEntity(entity);
        put.setHeaders(createBasicAuthHeaders());
        HttpResponse response = this.client.execute(put);
        return checkIfErrorAndReturnResponse(response);
    }

    private String checkIfErrorAndReturnResponse(HttpResponse response) throws IOException, AuthenticationFailedException, BankServiceDownException, BankException {
        int statusCode = response.getStatusLine().getStatusCode();
        String responseBody = response.getEntity() != null ? EntityUtils.toString(response.getEntity()) : "";

        if (statusCode >= 200 && statusCode < 300) {
            return responseBody;
        }

        if (statusCode >= 500) {
            throw new BankServiceDownException(
                    "Bank returned status " + statusCode + " with body: " + responseBody
            );
        }

        if (statusCode == 400) {
            throw new BankException(
                    "Bad request: " + responseBody
            );
        }

        if (statusCode == 401 || statusCode == 403) {
            throw new AuthenticationFailedException(
                    "Authentication has failed. Regenerate and add access token. Response body: " + responseBody
            );
        }

        throw new RuntimeException(
                "Unexpected response from bank. Status: " + statusCode + ", body: " + responseBody
        );
    }

    private Header[] createBasicAuthHeaders() {
        return new Header[]{
                new BasicHeader(AUTHORIZATION, createAccessToken()),
                new BasicHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE),
                new BasicHeader(ACCEPT, APPLICATION_JSON_VALUE)
        };
    }

    private String createAccessToken() {
        return "Bearer " + accessToken;
    }
}