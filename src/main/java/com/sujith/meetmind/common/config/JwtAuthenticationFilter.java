package com.sujith.meetmind.common.config;

import com.sujith.meetmind.common.security.CustomUserDetailsService;
import com.sujith.meetmind.common.security.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public JwtAuthenticationFilter(CustomUserDetailsService userDetailsService, JwtService jwtService){
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");

        //verifying if Bearer exists in the request
        if(authorizationHeader == null || !authorizationHeader.startsWith("Bearer")){
            filterChain.doFilter(request,response);
            return;
        }

        //extract JWT token
        String token = authorizationHeader.substring(7);

        //extract email
        String extractedEmailFromToken;
        try{
            extractedEmailFromToken = jwtService.extractEmail(token);
        }catch (JwtException | IllegalArgumentException ex){
            filterChain.doFilter(request,response);
            return;
        }

        //verify current request has no authentication object
        if(extractedEmailFromToken != null || SecurityContextHolder.getContext().getAuthentication() == null){

            //Load the user from DB using email
            UserDetails userDetails;
            try{
                userDetails = userDetailsService.loadUserByUsername(extractedEmailFromToken);
            }
            catch (UsernameNotFoundException ex){
                filterChain.doFilter(request,response);
                return;
            }

            //validate JWT token with the loaded user's email
            if(jwtService.validateToken(token,userDetails.getUsername())){

                //create authenticated Authentication object
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetails(request));

                //Store authentication in SecurityContext
                SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
                securityContext.setAuthentication(authentication);
                SecurityContextHolder.setContext(securityContext);
            }


        }

        //continue filter chain
        filterChain.doFilter(request,response);

    }
}
