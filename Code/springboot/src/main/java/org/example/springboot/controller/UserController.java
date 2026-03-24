package org.example.springboot.controller;

import org.example.springboot.common.Result;
import org.example.springboot.entity.User;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(
        origins = "http://localhost:8080",  // 只允许前端8080端口跨域（不要用*）
        allowCredentials = "true",         // 允许携带凭证（token、cookie等）
        allowedHeaders = "*",              // 允许所有请求头（包含token）
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE} // 允许所有常用请求方法
)
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userservice;

    @GetMapping("/selectAll")
    public Result selectALL(){
        return Result.success(userservice.selectAll());
    }

    //条件查询 - 支持多字段模糊搜索
    @GetMapping("/selectSearch")
    public Result selectSearch(@RequestParam String keyword){
        return Result.success(userservice.selectSearch(keyword));
    }
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam Integer pageNum,
                             @RequestParam Integer pageSize,
                             @RequestParam String keyword){
        return Result.success(userservice.selectPage(pageNum,pageSize,keyword));
    }
    @PostMapping("")
    public Result insert(@RequestBody User user){
        if(user.getId()==null){
            userservice.insert(user);
        }
       else {
           userservice.update(user);
        }
        return Result.success();
    }
    @DeleteMapping
    public Result delete(@RequestParam Integer id){
         userservice.delete(id);
         return Result.success();
    }
    @PostMapping("/login")
    public Result login(@RequestBody User user){
       User one = userservice.login(user);
       return Result.success(one);
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user){
       userservice.insert(user);
       return Result.success();



    }

}
