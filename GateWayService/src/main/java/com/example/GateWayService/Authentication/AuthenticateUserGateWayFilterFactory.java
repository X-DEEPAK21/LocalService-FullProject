package com.example.GateWayService.Authentication;


import com.example.GateWayService.AuthService.JwtToken;
import lombok.Data;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.OrderedGatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthenticateUserGateWayFilterFactory extends AbstractGatewayFilterFactory<AuthenticateUserGateWayFilterFactory.Config> {

    private final JwtToken jwtTokenService;

    public AuthenticateUserGateWayFilterFactory(JwtToken jwtTokenService){
        super(Config.class);
        this.jwtTokenService=jwtTokenService;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return new OrderedGatewayFilter(
                new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                String authorizationHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
                if (authorizationHeader == null) {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
                String token = authorizationHeader.split("Bearer ")[1];

                Long userIdFromToken =jwtTokenService.getUserIdFromToken(token);
                String userRoleFromToken=jwtTokenService.getUserRoleFromToken(token);

                exchange.getRequest()
                        .mutate()
                        .header("X-User-Id", userIdFromToken.toString())
                        .header("X-User-Role",userRoleFromToken)
                        .build();

                return chain.filter(exchange);

            }



        },5);
    }

    @Data
  public static class Config{

  }
}
