package org.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.springboot.entity.User;

import java.util.List;

public interface IUserService {

    List<User> selectAll();

    List<User> selectSearch(String keyword);


    IPage<User> selectPage(Integer pageNum, Integer pageSize, String keyword);

    void insert(User user);

    void update(User user);

    void delete(Integer id);

    User login(User user);
}
