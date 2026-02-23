/*
package com.netflix.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter
{
    private final JwtUtitl jwtUtitl;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwt = exteactJwtToken(request);
        String username=null;
        if (jwt !=null){
            jwtUtitl.getUsernameFromToken(jwt);
        }
        if(shouldProcessAuthentication(username)){
            processAuthentication(request,jwt,username);

        }
    }
    public  void processAuthentication(HttpServletRequest request,String jwt,String username){
        if (jwtUtitl.validateToken(jwt)){
            final var userDeatailsFromToken = createUserDeatailsFromToken(jwt, username);
            setAuthenticationInContext(request,userDeatailsFromToken);
        }
    }

    private void setAuthenticationInContext(HttpServletRequest request, UserDetails userDeatailsFromToken) {

        UsernamePasswordAuthenticationToken authenticationToken=
                new UsernamePasswordAuthenticationToken(userDeatailsFromToken,null,userDeatailsFromToken.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

    }

    private UserDetails createUserDeatailsFromToken(String jwt, String username) {
        final var role = jwtUtitl.getRoleFromToken(jwt);

        return User.builder()
                .username(username)
                .password("")
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_"+role)))
                .build();
    }

    private boolean shouldProcessAuthentication(String username) {
       return username!=null && SecurityContextHolder.getContext().getAuthentication()==null;
    }

    private String exteactJwtToken(HttpServletRequest request){
        final var authorization = request.getHeader("Authorization");
        final var requestURI = request.getRequestURI();

        if (authorization !=null && authorization.startsWith("Bearer ")){
            return authorization.substring(7);
        }
        else if ((requestURI.contains("/api/files/video/") || requestURI.contains("/api/files/image/") ) && request.getParameter("token")!=null){
            return request.getParameter("token");
    }
        return null;
    }


}
*/
package com.netflix.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtitl jwtUtitl;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Extract token
        String jwt = exteactJwtToken(request);
        String username = null;

        if (jwt != null) {
            username = jwtUtitl.getUsernameFromToken(jwt);
        }

        // Only authenticate if username exists and no authentication is set yet
        if (shouldProcessAuthentication(username)) {
            processAuthentication(request, jwt, username);
        }

        // VERY IMPORTANT — continue the filter chain
        filterChain.doFilter(request, response);
    }

    private void processAuthentication(HttpServletRequest request, String jwt, String username) {
        if (jwtUtitl.validateToken(jwt)) {
            UserDetails userDetailsFromToken = createUserDeatailsFromToken(jwt, username);
            setAuthenticationInContext(request, userDetailsFromToken);
        }
    }

    private void setAuthenticationInContext(HttpServletRequest request, UserDetails userDetailsFromToken) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userDetailsFromToken, null, userDetailsFromToken.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }

    private UserDetails createUserDeatailsFromToken(String jwt, String username) {
        final var role = jwtUtitl.getRoleFromToken(jwt);
        return User.builder()
                .username(username)
                .password("")// not used
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)))
                .build();
    }

    private boolean shouldProcessAuthentication(String username) {
        return username != null && SecurityContextHolder.getContext().getAuthentication() == null;
    }

    private String exteactJwtToken(HttpServletRequest request) {
        final var authorization = request.getHeader("Authorization");
        final var requestURI = request.getRequestURI();

        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        } else if ((requestURI.contains("/api/files/video/") || requestURI.contains("/api/files/image/"))
                && request.getParameter("token") != null) {
            return request.getParameter("token");
        }
        return null;
    }
}