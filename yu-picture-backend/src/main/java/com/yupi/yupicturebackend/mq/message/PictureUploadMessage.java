package com.yupi.yupicturebackend.mq.message;

import lombok.Data;

import java.io.Serializable;

@Data
public class PictureUploadMessage implements Serializable {

    private Long userId;

    private String fileUrl;

    private String picName;

    private Long spaceId;

    private static final long serialVersionUID = 1L;
}
