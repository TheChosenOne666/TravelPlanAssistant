package com.xiaolou.dogaiagent.demo.invoke;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;

/**
 * 阿里云灵积 HTTP调用
 *
 */
public class HttpAiInvoke {
    public static void main(String[] args) {
        // 替换为您的实际API密钥
        String apiKey = TestApiKey.API_KEY;

        // 构建请求JSON
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "qwen-plus");

        JSONObject input = new JSONObject();
        JSONObject[] messages = new JSONObject[2];

        messages[0] = new JSONObject();
        messages[0].set("role", "system");
        messages[0].set("content", "You are a helpful assistant.");

        messages[1] = new JSONObject();
        messages[1].set("role", "user");
        messages[1].set("content", "你是谁？");

        input.set("messages", messages);
        requestBody.set("input", input);

        JSONObject parameters = new JSONObject();
        parameters.set("result_format", "message");
        requestBody.set("parameters", parameters);

        // 发送请求
        String response = HttpRequest.post("https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .execute()
                .body();

        System.out.println(response);
    }
}
