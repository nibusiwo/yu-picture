package com.yupi.yupicturebackend.mq.consumer;

import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.mq.message.PictureUploadMessage;
import com.yupi.yupicturebackend.mq.producer.PictureMessageProducer;
import com.yupi.yupicturebackend.model.dto.picture.PictureUploadRequest;
import com.yupi.yupicturebackend.model.entity.User;
import com.yupi.yupicturebackend.model.vo.PictureVO;
import com.yupi.yupicturebackend.service.PictureService;
import com.yupi.yupicturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@RocketMQMessageListener(
        topic = PictureMessageProducer.TOPIC_PICTURE_UPLOAD,
        consumerGroup = "picture-upload-consumer-group"
)
@Slf4j
public class PictureUploadConsumer implements RocketMQListener<PictureUploadMessage> {

    @Resource
    private PictureService pictureService;

    @Resource
    private UserService userService;

    @Override
    public void onMessage(PictureUploadMessage message) {
        log.info("收到图片上传消息: {}", JSONUtil.toJsonStr(message));
        try {
            User user = userService.getById(message.getUserId());
            if (user == null) {
                log.error("用户不存在: {}", message.getUserId());
                return;
            }
            PictureUploadRequest pictureUploadRequest = new PictureUploadRequest();
            pictureUploadRequest.setFileUrl(message.getFileUrl());
            pictureUploadRequest.setPicName(message.getPicName());
            pictureUploadRequest.setSpaceId(message.getSpaceId());
            PictureVO pictureVO = pictureService.uploadPicture(message.getFileUrl(), pictureUploadRequest, user);
            log.info("图片上传成功, pictureId: {}", pictureVO.getId());
        } catch (Exception e) {
            log.error("图片上传失败: {}", JSONUtil.toJsonStr(message), e);
        }
    }
}
