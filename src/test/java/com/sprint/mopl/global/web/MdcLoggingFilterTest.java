package com.sprint.mopl.global.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.FilterChain;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class MdcLoggingFilterTest {

    private final MdcLoggingFilter filter = new MdcLoggingFilter();

    @Test
    @DisplayName("요청 중 MDC와 응답 헤더에 requestId·clientIp를 기록하고 종료 후 정리한다")
    void setsAndClearsMdcAndHeaders() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "203.0.113.10, 10.0.0.1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<String> capturedRequestId = new AtomicReference<>();
        AtomicReference<String> capturedClientIp = new AtomicReference<>();
        FilterChain chain = (req, res) -> {
            capturedRequestId.set(MDC.get(RequestTraceConstants.MDC_REQUEST_ID));
            capturedClientIp.set(MDC.get(RequestTraceConstants.MDC_CLIENT_IP));
        };

        filter.doFilter(request, response, chain);

        assertThat(capturedRequestId.get()).isNotBlank().hasSize(32);
        assertThat(capturedClientIp.get()).isEqualTo("203.0.113.10");
        assertThat(response.getHeader(RequestTraceConstants.REQUEST_ID_HEADER)).isEqualTo(capturedRequestId.get());
        assertThat(response.getHeader(RequestTraceConstants.CLIENT_IP_HEADER)).isEqualTo("203.0.113.10");
        assertThat(MDC.get(RequestTraceConstants.MDC_REQUEST_ID)).isNull();
        assertThat(MDC.get(RequestTraceConstants.MDC_CLIENT_IP)).isNull();
    }

    @Test
    @DisplayName("ClientIpResolver는 X-Forwarded-For → X-Real-Ip → remoteAddr 순으로 IP를 결정한다")
    void resolvesClientIpInPriorityOrder() {
        MockHttpServletRequest realIpReq = new MockHttpServletRequest();
        realIpReq.addHeader("X-Real-Ip", "198.51.100.7");
        assertThat(ClientIpResolver.resolve(realIpReq)).isEqualTo("198.51.100.7");

        MockHttpServletRequest directReq = new MockHttpServletRequest();
        directReq.setRemoteAddr("127.0.0.1");
        assertThat(ClientIpResolver.resolve(directReq)).isEqualTo("127.0.0.1");

        MockHttpServletRequest commaOnlyReq = new MockHttpServletRequest();
        commaOnlyReq.addHeader("X-Forwarded-For", " , ");
        commaOnlyReq.setRemoteAddr("127.0.0.1");
        assertThat(ClientIpResolver.resolve(commaOnlyReq)).isEqualTo("127.0.0.1");
    }
}
