package com.example.ecommerce.config;
import com.example.ecommerce.repository.util.JwtUtil;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.UserRepository;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) return true;

        String path = request.getRequestURI();
        String method = request.getMethod();
        boolean salesApi = path.startsWith("/api/sales/")
                || path.equals("/api/sales")
                || path.startsWith("/api/upload/")
                || (path.startsWith("/api/products") && !"GET".equals(method));
        boolean customerApi = path.startsWith("/api/cart/")
                || path.equals("/api/cart")
                || path.startsWith("/api/orders/")
                || path.equals("/api/orders");
        boolean protectedApi = salesApi || customerApi;

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (protectedApi) {
                response.setStatus(401);
                return false;
            }
            return true;
        }
        try {
            JwtUtil.TokenIdentity identity = jwtUtil.parseToken(authHeader.substring(7));
            User user = userRepository.findById(identity.userId()).orElse(null);
            if (user == null || Boolean.FALSE.equals(user.getEnabled())) {
                if (protectedApi) response.setStatus(401);
                return !protectedApi;
            }

            request.setAttribute("userId", identity.userId());
            request.setAttribute("username", identity.username());
            request.setAttribute("role", identity.role());

            if (salesApi && identity.role() != Role.SALES) {
                response.setStatus(403);
                return false;
            }
            if (customerApi && identity.role() != Role.CUSTOMER) {
                response.setStatus(403);
                return false;
            }
            return true;
        } catch (Exception e) {
            if (protectedApi) {
                response.setStatus(401);
                return false;
            }
            return true;
        }
    }
}
