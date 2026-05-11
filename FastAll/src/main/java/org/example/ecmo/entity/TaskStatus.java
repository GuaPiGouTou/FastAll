package org.example.ecmo.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TaskStatus {
    WAITING("waiting"),
    RUNNING("running"),
    COMPLETED("completed"),
    ERROR("error"),
    PAUSED("paused"),
    STOPPED("stopped");

    @EnumValue   // MyBatis-Plus 存储时使用的值
    @JsonValue   // Jackson 序列化时使用的值
    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}