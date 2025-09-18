// src/main/java/Dao/VideoDao.java
package Dao;

import Entity.Video;
import java.util.List;

public interface VideoDao {
    List<Video> search(String q, Integer categoryId, int page, int size);
    long count(String q, Integer categoryId);
    Video findById(int id);
    int create(Video v);
    void update(Video v);
    void delete(int id);
}
