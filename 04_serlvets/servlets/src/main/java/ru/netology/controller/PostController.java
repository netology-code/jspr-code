package ru.netology.controller;

import com.google.gson.Gson;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Reader;
import java.util.Map;

public class PostController {
  public static final String APPLICATION_JSON = "application/json";
  private static final Gson GSON = new Gson();
  private final PostService service;

  public PostController(PostService service) {
    this.service = service;
  }

  public void all(HttpServletResponse response) throws IOException {
    setJsonContentType(response);
    final var data = service.all();
    response.getWriter().print(GSON.toJson(data));
  }

  public void getById(long id, HttpServletResponse response) throws IOException {
    try {
      setJsonContentType(response);
      final var post = service.getById(id);
      response.getWriter().print(GSON.toJson(post));
    } catch (NotFoundException e) {
      sendError(response, HttpServletResponse.SC_NOT_FOUND, "Post not found");
    }
  }

  public void save(Reader body, HttpServletResponse response) throws IOException {
    try {
      setJsonContentType(response);
      final var post = GSON.fromJson(body, Post.class);
      final var savedPost = service.save(post);
      response.setStatus(HttpServletResponse.SC_CREATED);
      response.getWriter().print(GSON.toJson(savedPost));
    } catch (Exception e) {
      sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid post data");
    }
  }

  public void removeById(long id, HttpServletResponse response) throws IOException {
    try {
      service.removeById(id);
      response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (NotFoundException e) {
      sendError(response, HttpServletResponse.SC_NOT_FOUND, "Post not found");
    }
  }

  private void setJsonContentType(HttpServletResponse response) {
    response.setContentType(APPLICATION_JSON);
  }

  private void sendError(HttpServletResponse response, int status, String message) throws IOException {
    response.setStatus(status);
    response.getWriter().print(GSON.toJson(Map.of("error", message)));
  }
}
