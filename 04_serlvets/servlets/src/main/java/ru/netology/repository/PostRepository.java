package ru.netology.repository;

import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// Stub
public class PostRepository {
  private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
  private final AtomicLong nextId = new AtomicLong(1);

  public List<Post> all() {
    return new ArrayList<>(posts.values());
  }

  public Optional<Post> getById(long id) {
    return Optional.ofNullable(posts.get(id));
  }

  public Post save(Post post) {
    if (post.getId() == 0) {
      // Создание нового поста
      long newId = nextId.getAndIncrement();
      Post newPost = new Post(newId, post.getContent());
      posts.put(newId, newPost);
      return newPost;
    } else {
      // Обновление существующего поста
      if (posts.containsKey(post.getId())) {
        posts.put(post.getId(), post);
        return post;
      } else {
        // Стратегия: если поста нет, создаём новый с указанным ID
        posts.put(post.getId(), post);
        return post;
      }
    }
  }

  public void removeById(long id) {
    posts.remove(id);
  }
}
