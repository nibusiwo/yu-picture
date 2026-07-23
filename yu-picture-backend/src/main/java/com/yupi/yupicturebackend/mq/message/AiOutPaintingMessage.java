package com.yupi.yupicturebackend.mq.message;

import lombok.Data;

import java.io.Serializable;

@Data
public class AiOutPaintingMessage implements Serializable {

    private Long pictureId;

    private Long userId;

    private String taskId;

    private static final long serialVersionUID = 1L;
}
