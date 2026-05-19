package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiChatRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String requestText;
    private String responseText;
    private String type;
    private LocalDateTime createdAt;
}

