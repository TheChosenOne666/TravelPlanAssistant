package com.xiaolou.dogaiagent.controller;

import com.xiaolou.dogaiagent.agent.DogManus;
import com.xiaolou.dogaiagent.app.TravelApp;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequestMapping("/ai")
public class AiController {
    @Resource
    private TravelApp travelApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;

    //创建同步接口
//    @GetMapping("/travel_app/chat/sync")
//    public String doChatWithTravelAppSync(String message , String chatId){
//        return travelApp.doChat(message,chatId);
//    }

    //使用SSEEmiter创建异步接口，通过send方法持续向SseEmitter发送消息（类似IO操作）
    @GetMapping("/travel_app/chat/sse")
    public SseEmitter doChatWithTravelAppSseEmitter(String message , String chatId){
        //创建一个超时时间较长的SseEmitter，3分钟超时
        SseEmitter emitter = new SseEmitter(180000L);
        //获取Flux数据流并直接订阅
        travelApp.doChatByStream(message,chatId)
                .subscribe(
                        //处理每条消息
                        chunk ->{
                            try {
                                emitter.send(chunk);
                            } catch (IOException e) {
                                emitter.completeWithError(e);
                            }
                        },
                        //处理错误
                        emitter::completeWithError,
                        //处理完成
                        emitter::complete
                );
        return emitter;
    }

    /**
     * 流式调用Manus超级智能体
     * @param message
     * @return
     */
    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String message){
        DogManus dogManus = new DogManus(allTools,dashscopeChatModel);
        return dogManus.runStream(message);
    }
}
