package test.jva;

package com.example.orders.servlet;

import com.example.orders.model.Order;
import com.example.orders.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderServletTest {
    private OrderServlet servlet;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        servlet = new OrderServlet();
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        servlet.init();
    }

    @Test
    void testDoPostCreatesOrder() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        Order order = new Order();
        order.setDate(LocalDateTime.now());
        order.setCost(50.0);
        order.setProducts(List.of(new Product(1L,"P",50.0)));

        String json = mapper.writeValueAsString(order);
        when(req.getInputStream()).thenReturn(
                new DelegatingServletInputStream(new ByteArrayInputStream(json.getBytes()))
        );

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        when(resp.getOutputStream()).thenReturn(new DelegatingServletOutputStream(os));

        servlet.doPost(req, resp);

        verify(resp).setStatus(HttpServletResponse.SC_CREATED);
        String responseJson = os.toString();
        Order created = mapper.readValue(responseJson, Order.class);
        assertNotNull(created.getId());
        assertEquals(50.0, created.getCost());
    }
    
}
