package com.beko.DemoBank_v1.interceptors;

import com.beko.DemoBank_v1.exception.CustomError;
import com.beko.DemoBank_v1.helpers.authorization.JwtService;
import com.beko.DemoBank_v1.models.User;
import com.beko.DemoBank_v1.repository.UserRepository;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AppInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Autowired
    public AppInterceptor(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException, CustomError {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        if (uri.startsWith("/app") || uri.startsWith("/transact") || uri.startsWith("/logout") || uri.startsWith("/account")) {
            String header = request.getHeader("Authorization");

            if (!jwtService.isTokenIncluded(header)) {
                sendUnauthorized(response, "You need to be logged in.");
                return false;
            }

            String token = jwtService.getAccessTokenFromHeader(header);
            Claims claims = jwtService.decodeToken(token);
            if (claims == null || claims.getSubject() == null) {
                sendUnauthorized(response, "Invalid or expired token.");
                return false;
            }

            String email = claims.getSubject();
            User user = userRepository.getUserDetails(email);
            if (user == null) {
                sendUnauthorized(response, "You need to be logged in.");
                return false;
            }

            request.getSession().setAttribute("user", user);
            request.getSession().setAttribute("token", token);
        }

        return true;
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
    }
}
