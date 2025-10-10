package com.xiaolou.dogaiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.xiaolou.dogaiagent.agent.model.AgentState;
import org.springframework.ai.chat.messages.AssistantMessage;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;


/**
 *抽象基础代理类，用于状态管理和执行流程
 * 提供状态转换，内存管理和基于步骤的执行循环功能
 */
@Data
@Slf4j
public abstract class BaseAgent {
    //核心属性
    private String name;

    //提示词
    private String systemPrompt;
    private String nextPrompt;

    //代理状态
    private AgentState state = AgentState.IDLE;

    //执行步骤控制
    private int currentStep = 0;
    private int maxSteps = 10;

    //LLM大模型
    private ChatClient chatClient;

    //Memory会话记忆（自主维护会话上下文)
    private List<Message> messageList = new ArrayList<>();

    //定义出现重复助手信息的阈值
    private int duplicateThreshold = 2;



    /**
     * 执行代理
     * @param userPrompt 用户输入
     * @return
     */
//    public String run(String userPrompt){
//        //基础校验
//        if(this.state != AgentState.IDLE){
//            throw new RuntimeException("Cannot run agent from state"+ this.state);
//        }
//        if(StrUtil.isBlank(userPrompt)){
//            throw new RuntimeException("Cannot run agent with empty user prompt");
//        }
//        //执行更改状态
//        this.state = AgentState.RUNNING;
//        //记录消息上下文
//        messageList.add(new UserMessage(userPrompt));
//        //保存结果列表
//        List<String> results = new ArrayList<>();
//        try {
//            //执行循环
//            for (int i = 0; i < maxSteps && state !=AgentState.FINISHED; i++) {
//                int stepNumber = i + 1;
//                currentStep = stepNumber;
//                log.info("Executing step {}/{}", stepNumber, maxSteps);
//                //单步执行
//                String stepResult = step();
//                String result = "Step " + stepNumber + ": " + stepResult;
//                results.add(result);
//
//                //解决陷入无限循环问题
//                // 每一步 step 执行完都要检查是否陷入循环
//                if (isStuck()) {
//                    handleStuckState();
//                }
//            }
//
//            //检查是否超出步骤限制
//            if(currentStep >= maxSteps){
//                state = AgentState.FINISHED;
//                results.add("Terminated:Reached max steps("+ maxSteps+")");
//            }
//            return String.join("\n",results);
//        }catch (Exception e){
//            state = AgentState.ERROR;
//            log.error("error executing agent",e);
//            return "执行错误"+e.getMessage();
//        }finally {
//            //清理资源
//            this.cleanup();
//        }
//    }

    /**
     * 运行代理并返回结果流(流式输出)
     * @param userPrompt
     * @return
     */
    public SseEmitter runStream(String userPrompt){
        //创建SseEmitter，设置较长的超时时间，5分钟超时
        SseEmitter emitter = new SseEmitter(300000L);
        //使用线程异步处理，避免阻塞主线程
        CompletableFuture.runAsync(() -> {
            try {
                if (this.state != AgentState.IDLE) {
                    emitter.send("错误，无法从状态运行代理：" + this.state);
                    emitter.complete();
                    return;
                }
                if (StrUtil.isBlank(userPrompt)) {
                    emitter.send("错误，不能使用空提示词运行代理");
                    emitter.complete();
                    return;
                }

                //更改状态
                state = AgentState.RUNNING;
                //记录消息上下文
                messageList.add(new UserMessage(userPrompt));
                try {
                    //执行循环
                    for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                        int stepNumber = i + 1;
                        currentStep = stepNumber;
                        log.info("Executing step {}/{}", stepNumber, maxSteps);
                        //单步执行
                        String stepResult = step();
                        String result = "Step " + stepNumber + ": " + stepResult;

                        //解决陷入无限循环问题
                        // 每一步 step 执行完都要检查是否陷入循环
                        if (isStuck()) {
                            handleStuckState();
                        }
                        //发送每一步的结果
                        emitter.send(result);
                    }


                    //检查是否超出步骤限制
                    if (currentStep >= maxSteps) {
                        state = AgentState.FINISHED;
                        emitter.send("执行结束，达到最大步骤 (" + maxSteps + ")");
                    }
                    //正常完成
                    emitter.complete();
                } catch (Exception e) {
                    state = AgentState.ERROR;
                    log.error("执行智能体失败", e);
                    try {
                        emitter.send("执行错误：" + e.getMessage());
                        emitter.complete();
                    } catch (Exception ex) {
                        emitter.completeWithError(ex);
                    }
                } finally {
                    //清理资源
                    this.cleanup();
                }
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        //设置超时和完成回调
        emitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanup();
            log.warn("SSE connection timed out");
        });
        emitter.onCompletion(() -> {
            if(this.state == AgentState.RUNNING){
                this.state = AgentState.FINISHED;
            }
            this.cleanup();
            log.info("SSE connection completed");
        });
        return emitter;
    }

    /**
     * 处理陷入循环的状态
     */
    protected void handleStuckState() {
        String stuckPrompt = "观察到重复响应。考虑新策略，避免重复已尝试过的无效路径。";
        this.nextPrompt = stuckPrompt + "\n" + (this.nextPrompt != null ? this.nextPrompt : "");
        System.out.println("Agent detected stuck state. Added prompt: " + stuckPrompt);
    }

    /**
     * 检查代理是否陷入循环
     *
     * @return 是否陷入循环
     */
    protected boolean isStuck() {
        List<Message> messages = this.messageList;
        if (messages.size() < 2) {
            return false;
        }
        Message lastMessage = messages.get(messages.size() - 1);
        if (lastMessage.getText() == null || lastMessage.getText().isEmpty()) {
            return false;
        }
        // 计算重复内容出现次数
        int duplicateCount = 0;
        for (int i = messages.size() - 2; i >= 0; i--) {
            Message msg = messages.get(i);
            //instanceof判断是否是助手消息，只有是助手消息重复才++
            if (msg instanceof AssistantMessage &&
                    lastMessage.getText().equals(msg.getText())) {
                duplicateCount++;
            }
        }
        return duplicateCount >= this.duplicateThreshold;
    }

    /**
     * 定义单个步骤
     * @return
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void cleanup(){
        //子类可以重写这个方法来清理资源
    }
}
