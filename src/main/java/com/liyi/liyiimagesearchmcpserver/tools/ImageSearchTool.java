package com.liyi.liyiimagesearchmcpserver.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Pexels 图片搜索工具类（Hutool 版本）
 * 对接 Pexels API 实现网络图片搜索
 */
@Service
public class ImageSearchTool {

    /**
     * Pexels API 密钥
     */
    @Value("${pexels.api.key}")
    private String PEXELS_API_KEY;

    // Pexels 搜索图片 API 地址
    private static final String PEXELS_SEARCH_API = "https://api.pexels.com/v1/search";

    /**
     * 搜索网络图片（Spring AI Tool 对外暴露的方法）
     * @param query 搜索关键词
     * @return 格式化的图片信息字符串
     */
    @Tool(description = "Search for high-quality images from Pexels by keyword")
    public String searchImage(@ToolParam(description = "Image search keyword, e.g. nature, cat, sunset") String query) {
        // 1. 校验关键词
        if (query == null || query.isBlank()) {
            return "搜索关键词不能为空，请输入有效的图片搜索关键词";
        }

        try {
            Map<String, String> params = new HashMap<>();
            params.put("query", query);

            // 3. 构建请求头（逐行放入，传统写法）
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", System.getenv("api_key"));

            // 4. Hutool 发送 GET 请求
            String jsonResponse = HttpUtil.createGet(PEXELS_SEARCH_API)
                    .addHeaders(headers)
                    .formStr(params)
                    .execute()
                    .body();

            // 5. 格式化返回结果
            return formatImageResult(jsonResponse);


        } catch (Exception e) {
            return "图片搜索发生异常：" + e.getMessage();
        }
    }

    /**
     * Hutool 格式化 JSON 结果
     */
    private String formatImageResult(String jsonResponse) {
        try {
            // Hutool 解析 JSON
            JSONObject resultObj = JSONUtil.parseObj(jsonResponse);
            JSONArray photos = resultObj.getJSONArray("photos");

            if (photos == null || photos.isEmpty())
                return "未搜索到相关图片，请更换关键词重试";

            StringBuilder sb = new StringBuilder();
            sb.append("搜索成功，共找到 ").append(photos.size()).append(" 张图片：\n\n");

            // 遍历前 5 张
            for (int i = 0; i < Math.min(5, photos.size()); i++) {
                JSONObject photo = photos.getJSONObject(i);
                JSONObject src = photo.getJSONObject("src");

                sb.append("【图片").append(i + 1).append("】\n");
                sb.append("ID：").append(photo.getInt("id")).append("\n");
                sb.append("描述：").append(photo.getStr("alt")).append("\n");
                sb.append("高清图片链接：").append(src.getStr("large")).append("\n");
                sb.append("摄影师：").append(photo.getStr("photographer")).append("\n\n");
            }

            return sb.toString();

        } catch (Exception e) {
            return "解析图片信息失败：" + e.getMessage();
        }
    }
}