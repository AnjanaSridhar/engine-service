package engine.roundup.utils;

import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiCallerTest {

    private CloseableHttpClient httpClient;
    private ApiCaller apiCaller;

    @BeforeEach
    void setUp() {
        httpClient = mock(CloseableHttpClient.class);
        apiCaller = new ApiCaller("test-token", httpClient);
    }

    @Test
    void getResource_returnsBody_on2xxResponse() throws Exception, AuthenticationFailedException, BankServiceDownException {
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        when(statusLine.getStatusCode()).thenReturn(200);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(response.getEntity()).thenReturn(new StringEntity("ok-body"));
        when(httpClient.execute(any(HttpGet.class))).thenReturn(response);

        String result = apiCaller.getResource("http://example.com");

        assertEquals("ok-body", result);
    }

    @Test
    void getResource_throwsBankServiceDown_on5xx() throws Exception {
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        when(statusLine.getStatusCode()).thenReturn(503);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(response.getEntity()).thenReturn(new StringEntity("server-error"));
        when(httpClient.execute(any(HttpGet.class))).thenReturn(response);

        BankServiceDownException ex = assertThrows(
                BankServiceDownException.class,
                () -> apiCaller.getResource("http://example.com")
        );

        assertTrue(ex.getMessage().contains("503"));
        assertTrue(ex.getMessage().contains("server-error"));
    }

    @Test
    void getResource_throwsAuthenticationFailed_on401Or403() throws Exception {
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        when(statusLine.getStatusCode()).thenReturn(401);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(response.getEntity()).thenReturn(new StringEntity("unauthorized"));
        when(httpClient.execute(any(HttpGet.class))).thenReturn(response);

        AuthenticationFailedException ex = assertThrows(
                AuthenticationFailedException.class,
                () -> apiCaller.getResource("http://example.com")
        );

        assertTrue(ex.getMessage().contains("unauthorized"));
    }

    @Test
    void getResource_throwsRuntimeException_onOtherNon2xx() throws Exception {
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        when(statusLine.getStatusCode()).thenReturn(400);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(response.getEntity()).thenReturn(new StringEntity("bad-request"));
        when(httpClient.execute(any(HttpGet.class))).thenReturn(response);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> apiCaller.getResource("http://example.com")
        );

        assertTrue(ex.getMessage().contains("400"));
        assertTrue(ex.getMessage().contains("bad-request"));
    }

    @Test
    void getResource_handlesNullEntity() throws Exception, AuthenticationFailedException, BankServiceDownException {
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        when(statusLine.getStatusCode()).thenReturn(204);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(response.getEntity()).thenReturn(null);
        when(httpClient.execute(any(HttpGet.class))).thenReturn(response);

        String result = apiCaller.getResource("http://example.com");

        assertEquals("", result);
    }
}