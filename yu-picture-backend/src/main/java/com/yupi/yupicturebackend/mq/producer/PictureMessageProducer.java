package com.yupi.yupicturebackend.mq.producer;

import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.mq.message.AiOutPaintingMessage;
import com.yupi.yupicturebackend.mq.message.PictureUploadMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class PictureMessageProducer {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public static final String TOPIC_PICTURE_UPLOAD = "picture-upload";
    public static final String TOPIC_AI_OUT_PAINTING = "ai-out-painting";

    public void sendPictureUploadMessage(PictureUploadMessage message) {
        try {
            rocketMQTemplate.asyncSend(TOPIC_PICTURE_UPLOAD, MessageBuilder.withPayload(message).build(), new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    log.info("图片上传消息发送成功: {}", JSONUtil.toJsonStr(message));
                }

                @Override
                public void onException(Throwable e) {
                    log.error("图片上传消息发送失败: {}", JSONUtil.toJsonStr(message), e);
                }
            });
        } catch (Exception e) {
            log.error("发送图片上传消息异常", e);
        }
    }

    public void sendAiOutPaintingMessage(AiOutPaintingMessage message) {
        try {
            rocketMQTemplate.asyncSend(TOPIC_AI_OUT_PAINTING, MessageBuilder.withPayload(message).build(), new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    log.info("AI扩图消息发送成功: {}", JSONUtil.toJsonStr(message));
                }

                @Override
                public void onException(Throwable e) {
                    log.error("AI扩图消息发送失败: {}", JSONUtil.toJsonStr(message), e);
                }
            });
        } catch (Exception e) {
            log.error("发送AI扩图消息异常", e);
        }
    }
}
