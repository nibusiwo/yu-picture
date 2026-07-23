package com.yupi.yupicturebackend.api.imagesearch.sub;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.exception.BusinessException;
import com.yupi.yupicturebackend.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 获取以图搜图页面地址（step 1）
 */
@Slf4j
public class GetImagePageUrlApi {

    /**
     * 获取以图搜图页面地址
     *
     * @param imageUrl
     * @return
     */
    public static String getImagePageUrl(String imageUrl) {
        // image 参数需要进行 URL 编码，例如：https%3A%2F%2Fwww.codefather.cn%2Flogo.png
        //tn: pc
        //from: pc
        //image_source: PC_UPLOAD_URL
        //sdkParams:
        // 1. 准备请求参数
        Map<String, Object> formData = new HashMap<>();
        // 按百度以图搜图接口要求，对图片地址进行 URL 编码；
        // 如果不编码，部分图片链接会导致接口报错或返回非预期结果
        String encodedImageUrl = URLUtil.encode(imageUrl, StandardCharsets.UTF_8);
        formData.put("image", encodedImageUrl);
        formData.put("tn", "pc");
        formData.put("from", "pc");
        formData.put("image_source", "PC_UPLOAD_URL");
        // 获取当前时间戳
        long uptime = System.currentTimeMillis();
        // 请求地址
        String url = "https://graph.baidu.com/upload?uptime=" + uptime;
        try {
            // 2. 发送请求
            HttpResponse httpResponse = HttpRequest.post(url)
                    // 设置常见浏览器 UA，避免被百度识别为异常请求
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .form(formData)
                    // 适当延长超时时间，避免网络稍慢时直接失败
                    .timeout(10000)
                    .execute();
            if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
                log.error("调用百度以图搜图接口失败，状态码：{}，响应体：{}", httpResponse.getStatus(), httpResponse.body());
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "以图搜图接口调用失败（状态码异常）");
            }
            // 解析响应
            // {"status":0,"msg":"Success","data":{"url":"https://graph.baidu.com/sc","sign":"1262fe97cd54acd88139901734784257"}}
            String body = httpResponse.body();
            Map<String, Object> result = JSONUtil.toBean(body, Map.class);
            // 3. 处理响应结果
            if (result == null || !Integer.valueOf(0).equals(result.get("status"))) {
                String msg = (String) result.getOrDefault("msg", "unknown");
                log.error("调用百度以图搜图接口失败，返回内容异常：{}", body);
                throw new BusinessException(ErrorCode.OPERATION_ERROR,
                        "以图搜图接口调用失败（返回内容异常，msg=" + msg + "）");
            }
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            // 对 URL 进行解码
            String rawUrl = (String) data.get("url");
            String searchResultUrl = URLUtil.decode(rawUrl, StandardCharsets.UTF_8);
            // 如果 URL 为空
            if (StrUtil.isBlank(searchResultUrl)) {
                log.error("调用百度以图搜图接口失败，未返回有效的结果地址，返回内容：{}", body);
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "以图搜图接口调用失败（未返回结果地址）");
            }
            return searchResultUrl;
        } catch (BusinessException e) {
            // 已经封装好的业务异常，直接抛出，保留原始错误信息，方便排查问题
            throw e;
        } catch (Exception e) {
            log.error("调用百度以图搜图接口失败，未知异常", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "搜索失败：" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // 测试以图搜图功能
        String imageUrl = "https://www.codefather.cn/logo.png";
        String searchResultUrl = getImagePageUrl(imageUrl);
        System.out.println("搜索成功，结果 URL：" + searchResultUrl);
    }
}
