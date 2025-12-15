package main.java.com.example.servlet;

import com.example.orders.model.Order;
import com.example.orders.repo.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "OrderServlet", urlPatterns = "/orders/*")
public class OrderServlet extends HttpServlet {
    private final OrderRepository repo = new OrderRepository();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        mapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        resp.setContentType("application/json");
        if (path == null || "/".equals(path)) {
            List<Order> all = repo.findAll();
            mapper.writeValue(resp.getOutputStream(), all);
        } else {
            String idStr = path.replaceFirst("/", "");
            Long id = Long.parseLong(idStr);
            Optional<Order> order = repo.findById(id);
            if (order.isPresent()) {
                mapper.writeValue(resp.getOutputStream(), order.get());
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                mapper.writeValue(resp.getOutputStream(),
                        java.util.Map.of("error", "Order not found"));
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Order order = mapper.readValue(req.getInputStream(), Order.class);

        repo.save(order);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        mapper.writeValue(resp.getOutputStream(), order);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Long id = Long.parseLong(path.replaceFirst("/", ""));
        Order updated = mapper.readValue(req.getInputStream(), Order.class);
        updated.setId(id); // ensure id is set
        if (repo.findById(id).isPresent()) {
            repo.save(updated);
            resp.setContentType("application/json");
            mapper.writeValue(resp.getOutputStream(), updated);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getOutputStream(), java.util.Map.of("error","Order not found"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Long id = Long.parseLong(path.replaceFirst("/", ""));
        boolean removed = repo.deleteById(id);
        if (removed) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            mapper.writeValue(resp.getOutputStream(), java.util.Map.of("error","Order not found"));
        }
    }
}

