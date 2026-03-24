package org.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.springboot.entity.User;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.IUserService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements IUserService {

//    调用mapper层
    @Autowired
    private UserMapper userMapper;


    @Override
    public List<User> selectAll() {
        return userMapper.selectList(null);
    }

    public List<User> selectSearch (String keyword) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        // 多字段模糊搜索：name、username、address、email、phone、sex
        queryWrapper.like(keyword != null && !keyword.equals(""), User::getName, keyword)
                   .or().like(keyword != null && !keyword.equals(""), User::getUsername, keyword)
                   .or().like(keyword != null && !keyword.equals(""), User::getAddress, keyword)
                   .or().like(keyword != null && !keyword.equals(""), User::getEmail, keyword)
                   .or().like(keyword != null && !keyword.equals(""), User::getPhone, keyword)
                   .or().like(keyword != null && !keyword.equals(""), User::getSex, keyword);
        List<User> list = userMapper.selectList(queryWrapper);
        return list;

    }

    @Override
    public IPage<User> selectPage(Integer pageNum, Integer pageSize, String keyword) {
       Page<User> page = new Page<>(pageNum,pageSize);
       LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
       // 多字段模糊搜索：name、username、address、email、phone、sex
       queryWrapper.like(keyword != null && !keyword.equals(""), User::getName, keyword)
                  .or().like(keyword != null && !keyword.equals(""), User::getUsername, keyword)
                  .or().like(keyword != null && !keyword.equals(""), User::getAddress, keyword)
                  .or().like(keyword != null && !keyword.equals(""), User::getEmail, keyword)
                  .or().like(keyword != null && !keyword.equals(""), User::getPhone, keyword)
                  .or().like(keyword != null && !keyword.equals(""), User::getSex, keyword);
       Page<User> userPage = userMapper.selectPage(page,queryWrapper);
       return userPage;
    }

    @Override
    public void insert(User user) {
        //用户名非空校验
        if(user.getName()==null||user.getName().equals("")){
            throw new ServiceException("用户名不能为空");
        }
        //用户名唯一校验
        LambdaQueryWrapper<User> queryWrapper= new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getName,user.getName());
        User one = userMapper.selectOne(queryWrapper);
        if(one !=null){
            throw new ServiceException("该用户名已存在");
        }
        if(user.getPassword()==null||user.getPassword().equals("")){
            user.setPassword("123456");
        }
        userMapper.insert(user);
    }


    @Override
    public void update(User user) {
        userMapper.updateById(user);
    }

    @Override
    public void delete(Integer id) {
        userMapper.deleteById(id);
    }

    @Override
    public User login(User user) {
       //1.用户名密码非空校验
        if(user.getName()==null||user.getName().equals("")){
            throw new ServiceException("用户不能为空");
        }
        if(user.getPassword()==null||user.getPassword().equals("")){
            throw new ServiceException("密码不能为空");
        }
        LambdaQueryWrapper<User> queryWrapper= new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getName,user.getName());
        queryWrapper.eq(User::getPassword,user.getPassword());
        User one = userMapper.selectOne(queryWrapper);
        if(one ==null){
            throw new ServiceException("用户名或者密码错误");
        }
        //登录成功返回token
        String token=TokenUtils.createToken(one.getId().toString(),one.getPassword());
        one.setToken(token);
       return one;


    }
}
