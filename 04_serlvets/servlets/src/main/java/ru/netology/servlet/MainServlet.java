package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {
  private PostController controller;

  @Override
  public void init() {
    final var repository = new PostRepository();
    final var service = new PostService(repository);
    controller = new PostController(service);
  }

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    try {
      final var path = req.getRequestURI().getPath();
      final var method = req.getMethod();

      if ("GET".equals(method) && "/api/posts".equals(path)) {
        controller.all(resp);
        return;
      }
      if ("GET".equals(method) && path.matches("/api/posts/\\d+")) {
        handleGetById(path, resp);
        return;
      }
      if ("POST".equals(method) && "/api/posts".equals(path)) {
        controller.save(req.getReader(), resp);
        return;
      }
      if ("DELETE".equals(method) && path.matches("/api/posts/\\d+")) {
        handleDeleteById(path, resp);
        return;
      }
      resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (Exception e) {
      e.printStackTrace();
      resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

  private void handleGetById(String path, HttpServletResponse resp) throws IOException {
    long id = extractIdFromPath(path);
    controller.getById(id, resp);
  }

  private void handleDeleteById(String path, HttpServletResponse resp) throws IOException {
    long id = extractIdFromPath(path);
    controller.removeById(id, resp);
  }

  private long extractIdFromPath(String path) {
    String idStr = path.substring(path.lastIndexOf("/") + 1);
    return Long.parseLong(idStr);
  }
}
