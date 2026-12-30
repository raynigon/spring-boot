package com.raynigon.ecs.logging.access.server

import com.raynigon.ecs.logging.access.helper.FakeServletInputStream
import jakarta.servlet.FilterChain
import jakarta.servlet.FilterConfig
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import spock.lang.Specification

class EcsAccessLoggingFilterSpec extends Specification {

    def "does not touch the body of a multipart request with content type '#contentType'"() {
        given:
        EcsAccessLoggingFilter filter = activeFilter()
        HttpServletRequest request = Mock()
        HttpServletResponse response = Mock()
        FilterChain chain = Mock()

        when:
        filter.doFilter(request, response, chain)

        then: "the original, unwrapped request and response reach the chain"
        _ * request.getContentType() >> contentType
        1 * chain.doFilter({ it.is(request) }, { it.is(response) })
        0 * request.getInputStream()

        where:
        contentType << ["multipart/form-data; boundary=abc", "Multipart/Form-Data; boundary=abc"]
    }

    def "captures the body of a request with content type '#contentType'"() {
        given:
        EcsAccessLoggingFilter filter = activeFilter()
        HttpServletRequest request = Mock()
        request.getContentType() >> contentType
        request.getMethod() >> "POST"
        request.getInputStream() >> new FakeServletInputStream('{"a":1}'.bytes)
        HttpServletResponse response = Mock()
        FilterChain chain = Mock()

        when:
        filter.doFilter(request, response, chain)

        then: "the request and response reaching the chain are wrapped"
        1 * chain.doFilter({ !it.is(request) }, { !it.is(response) })

        where:
        contentType << ["application/json", null]
    }

    private EcsAccessLoggingFilter activeFilter() {
        EcsAccessLoggingFilter filter = new EcsAccessLoggingFilter()
        // TeeFilter captures nothing until init() has activated it
        FilterConfig filterConfig = Mock()
        filterConfig.getInitParameter(_) >> null
        filter.init(filterConfig)
        return filter
    }
}
