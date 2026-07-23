package com.yupi.yupicturebackend.mq.consumer;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.api.aliyunai.AliYunAiApi;
import com.yupi.yupicturebackend.api.aliyunai.model.GetOutPaintingTaskResponse;
import com.yupi.yupicturebackend.mq.message.AiOutPaintingMessage;
import com.yupi.yupicturebackend.mq.producer.PictureMessageProducer;
import com.yupi.yupicturebackend.model.entity.Picture;
import com.yupi.yupicturebackend.service.PictureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@RocketMQMessageListener(
        topic = PictureMessageProducer.TOPIC_AI_OUT_PAINTING,
        consumerGroup = "ai-out-painting-consumer-group"
)
@Slf4j
public class AiOutPaintingConsumer implements RocketMQListener<AiOutPaintingMessage> {

    @Resource
    private AliYunAiApi aliYunAiApi;

    @Resource
    private PictureService pictureService;

    private static final String TASK_STATUS_SUCCEEDED = "SUCCEEDED";
    private static final String TASK_STATUS_FAILED = "FAILED";

    @Override
    public void onMessage(AiOutPaintingMessage message) {
        log.info("收到AI扩图消息: {}", JSONUtil.toJsonStr(message));
        try {
            String taskId = message.getTaskId();
            if (StrUtil.isBlank(taskId)) {
                log.error("任务ID为空");
                return;
            }
            int maxRetry = 30;
            int retryCount = 0;
            while (retryCount < maxRetry) {
                GetOutPaintingTaskResponse response = aliYunAiApi.getOutPaintingTask(taskId);
                String status = response.getOutput().getTaskStatus();
                if (TASK_STATUS_SUCCEEDED.equals(status)) {
                    String resultUrl = response.getOutput().getOutputImageUrl();
                    Picture picture = new Picture();
                    picture.setId(message.getPictureId());
                    picture.setUrl(resultUrl);
                    boolean updated = pictureService.updateById(picture);
                    log.info("AI扩图完成, pictureId: {}, updated: {}", message.getPictureId(), updated);
                    return;
                } else if (TASK_STATUS_FAILED.equals(status)) {
                    log.error("AI扩图任务失败, taskId: {}, message: {}", taskId, response.getOutput().getMessage());
                    return;
                }
                retryCount++;
                Thread.sleep(2000);
            }
            log.error("AI扩图任务超时, taskId: {}", taskId);
        } catch (Exception e) {
            log.error("处理AI扩图消息失败", e);
        }
    }
}
