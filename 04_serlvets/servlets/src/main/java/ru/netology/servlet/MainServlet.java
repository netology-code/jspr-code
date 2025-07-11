package ru.netology.servlet;


import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.config.JavaConfig;
import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;



public class MainServlet extends HttpServlet {
    private PostController controller;
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(JavaConfig.class);


    @Override
    public void init() {
        controller = new PostController(context.getBean(PostService.class));
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        final var path = req.getRequestURI();
        if (path.equals("/api/posts")) {
            controller.all(resp);
        }
        if (path.matches("/api/posts/\\d+")) {
            System.out.println();
            final var postId = Long.parseLong(String.valueOf(path.substring(path.lastIndexOf("/" )).charAt(1)));
            try {
                controller.getById(postId, resp);
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        final var path = req.getRequestURI();
        if (path.equals("/api/posts")) {
            controller.save(req.getReader(), resp);
        }
    }
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        final var path = req.getRequestURI();
        if (path.matches("/api/posts/\\d+")) {
            final var postId = Long.parseLong(String.valueOf(path.substring(path.lastIndexOf("/" )).charAt(1)));
            try {
                controller.removeById(postId, resp);
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
    }
}

