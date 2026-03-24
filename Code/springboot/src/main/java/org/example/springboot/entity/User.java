package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user")  // MyBatis Plus 的表名注解
public class User {

    @TableId(type = IdType.AUTO)  // MyBatis Plus 的主键注解
    private Integer id;

    private String username;
    private String password;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String avatar;
    private String sex;
    private Integer age;
    private String infos;
    private String role;

    @TableField(exist = false)
    private String token;
}