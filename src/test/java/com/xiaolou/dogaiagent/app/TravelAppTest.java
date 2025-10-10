package com.xiaolou.dogaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;


@SpringBootTest
class TravelAppTest {

    @Resource
    private TravelApp travelApp;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message ="你好，我是小楼";
        String answer = travelApp.doChat(message,chatId);
        Assertions.assertNotNull(answer);
        //第二轮
        message ="我想要在福建找一个适合和朋友一起去玩的地方景点";
        answer = travelApp.doChat(message,chatId);
        Assertions.assertNotNull(answer);
        //第三轮
        message ="我要找的是什么地方特色的食物，帮我回忆一下";
        answer = travelApp.doChat(message,chatId);
        Assertions.assertNotNull(answer);
    }


    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        String message ="你好，我是小楼,我想要和另一半有一个时长为3天的独特的旅游体验规划安排,如何计划";
        TravelApp.TravelReport travelReport = travelApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(travelReport);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message ="我的预算不多，只有500块钱怎么规划才能穷游3天";
        String answer = travelApp.doChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithTools() {

        // 测试联网搜索问题的答案
            testMessage("国庆打算和女朋友在福建约会，推荐几个治愈的小众打卡地？");

            // 测试网页抓取：旅游规划案例分析
            testMessage("最近学习压力太大了，怎么通过旅游来放松");

            // 测试资源下载：图片下载
            testMessage("下载一张厦门鼓浪屿的图片");

            // 测试终端操作：执行代码
            testMessage("执行 Python3 脚本来生成数据分析报告");

            // 测试文件操作：保存用户档案
            testMessage("保存我的旅游规划档案为文件");

            // 测试 PDF 生成
            testMessage("生成一份'国庆旅游计划清单'PDF，包含餐厅预订、活动流程和景点打卡");

    }

        private void testMessage(String message) {
            String chatId = UUID.randomUUID().toString();
            String answer = travelApp.doChatWithTools(message, chatId);
            Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
        // 测试地图 MCP
//        String message = "我在福建福州东街口，请帮我找个约会地点";
//        String answer =  travelApp.doChatWithMcp(message, chatId);
//        Assertions.assertNotNull(answer);
        // 测试图片搜索 MCP
        String message = "帮我搜索一些萨摩耶狗在游泳池里玩耍的图片";
        String answer =  travelApp.doChatWithMcp(message, chatId);
        Assertions.assertNotNull(answer);
    }
}
