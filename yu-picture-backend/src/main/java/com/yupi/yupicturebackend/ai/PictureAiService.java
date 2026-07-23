package com.yupi.yupicturebackend.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import java.util.List;

public interface PictureAiService {

    @SystemMessage("""
            你是一个专业的图片标签生成助手。
            请根据用户提供的图片信息，生成3-5个相关的标签。
            标签应该简洁、准确，便于搜索和分类。
            只返回标签列表，不要其他解释。
            """)
    List<String> generateTags(@UserMessage String pictureInfo);

    @SystemMessage("""
            你是一个专业的图片描述生成助手。
            请根据用户提供的图片信息，生成一段简洁、准确的图片描述。
            描述应该包含图片的主要内容、风格、色调等信息。
            描述长度控制在50-100字以内。
            只返回描述内容，不要其他解释。
            """)
    String generateDescription(@UserMessage String pictureInfo);

    @SystemMessage("""
            你是一个图片搜索助手。
            请将用户的自然语言搜索请求转换为结构化的搜索关键词。
            只返回关键词列表，不要其他解释。
            """)
    List<String> parseSearchQuery(@UserMessage String naturalLanguageQuery);
}
