package Ecom.Ecommerce.security.filter;

import Ecom.Ecommerce.security.CustomerUserDetailsService;
import Ecom.Ecommerce.utils.CookieUtil;
import Ecom.Ecommerce.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtRequestFilter extends OncePerRequestFilter {

    private CustomerUserDetailsService customerUserDetailsService;

    private JwtUtil jwtUtil;

    public JwtRequestFilter(CustomerUserDetailsService customerUserDetailsService, JwtUtil jwtUtil) {
        this.customerUserDetailsService = customerUserDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authorizationParams = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        try {
            if (authorizationParams != null && authorizationParams.startsWith("Bearer ")) {
                jwt = authorizationParams.substring(7);
            } else {
                jwt = CookieUtil.getJwtFromCookie(request);
            }

            if (jwt != null && !jwt.isEmpty()) {
                username = jwtUtil.extractUsername(jwt);
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customerUserDetailsService.loadUserByUsername(username);

                if (jwtUtil.validateToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    usernamePasswordAuthenticationToken.
                            setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                }
            }
        } catch (Exception exception) {SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
