package com.xyz.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class GatewayRoutesTest {

    @Autowired
    RouteLocator routeLocator;

    private Map<String, Route> routes() {
        return routeLocator.getRoutes().collectList().block().stream()
                .collect(Collectors.toMap(Route::getId, r -> r));
    }

    @Test
    void la_route_port_service_pointe_vers_le_port_8082() {
        Route route = routes().get("port-service");

        assertNotNull(route);
        assertEquals("http://localhost:8082", route.getUri().toString());
    }

    @Test
    void la_route_pedestal_service_pointe_vers_le_port_8081() {
        Route route = routes().get("pedestal-service");

        assertNotNull(route);
        assertEquals("http://localhost:8081", route.getUri().toString());
    }

    @Test
    void la_route_consumption_service_pointe_vers_le_port_8083() {
        Route route = routes().get("consumption-service");

        assertNotNull(route);
        assertEquals("http://localhost:8083", route.getUri().toString());
    }
}