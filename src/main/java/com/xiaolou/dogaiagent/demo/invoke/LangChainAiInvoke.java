package com.xiaolou.dogaiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
public class LangChainAiInvoke {
    public static void main(String[] args) {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
                .apiKey(TestApiKey.API_KEY)
                .modelName("qwen-max")
                .build();
        String answer = qwenChatModel.chat("我是小楼，正在开发AI超级智能体");
        System.out.println(answer);
    }
}
