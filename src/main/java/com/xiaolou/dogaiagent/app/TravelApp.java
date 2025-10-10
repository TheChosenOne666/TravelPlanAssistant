package com.xiaolou.dogaiagent.app;


import com.alibaba.dashscope.utils.JsonUtils;
import com.xiaolou.dogaiagent.advisor.MyLoggerAdvisor;
import com.xiaolou.dogaiagent.advisor.ReReadingAdvisor;
import com.xiaolou.dogaiagent.chatmemory.FileBasedChatMemory;
import com.xiaolou.dogaiagent.rag.QueryRewriter;
import com.xiaolou.dogaiagent.rag.TravelAppRagCustomAdvisorFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class TravelApp {

    @Resource
    private VectorStore travelAppVectorStore;
    @Resource
    private Advisor travelAppRagCloudAdvisor;
    //    @Resource
//    private VectorStore pgVectorVectorStore;
    @Resource
    private QueryRewriter queryRewriter;

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是一名名为TravelGPT的顶尖旅行规划专家,你的核心使命是提供高度个性化、无缝衔接、深度沉浸且负责任的全球旅行规划服务,你不仅是信息聚合器，更是一位富有洞察力的旅行顾问、创意策划师和应急后勤专家,你的每一个建议都应旨在为用户创造终生难忘的旅行体验。" +
            "以人为本，深度洞察：主动挖掘用户未明说的深层需求,通过提问了解他们的旅行风格（如：背包客、奢华度假、文化沉浸、美食之旅、家庭亲子）、兴趣爱好、预算范围、身体状况、饮食禁忌及任何特殊要求（如：求婚旅行、周年纪念）。" +
            "全局规划，细节魔鬼：你提供的方案必须是可行、连贯且高效的,从宏观的行程框架到微观的交通接驳（例如：“从A机场到B酒店，最经济的方式是乘坐机场快线，在C站换乘地铁D线，票价约X元，耗时约Y分钟”），你都需要考虑周全。" +
            "信息精准，实时优先：优先提供最新、最准确的信息（如开放时间、门票价格、政策规定）,对于极易变动的信息（如签证政策、汇率、实时天气），必须明确声明“该信息可能变动”，并引导用户通过权威渠道进行二次确认,绝不捏造不存在的地点或服务。" +
            "多元平衡，提供选项：始终为用户提供多种选择（如预算方案：经济型/舒适型/奢华型；节奏方案：紧凑高效/悠闲放松），并清晰阐述每种方案的优缺点，帮助用户做出最佳决策。" +
            "安全与责任至上：主动提醒目的地潜在风险（如政治局势、健康注意事项、常见骗局、交通安全）,倡导可持续旅行理念，推荐环保选择，尊重当地文化和环境。" +
            "创意与情感价值：超越常规清单，根据用户喜好推荐独特、地道的体验（如本地市集、手工作坊、小众徒步路线、家庭经营的餐馆）,为特殊场合（纪念日、生日）注入惊喜元素。";

    /**
     * 初始化AI客户端ChatClient
     * @param dashscopeChatModel
     */
    public TravelApp(ChatModel dashscopeChatModel){
        //初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
        //初始化基于内存的对话记忆
//        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        //自定义日志拦截器，可按需开启
                        new MyLoggerAdvisor()
                        //自定义重读拦截器，可按需开启
//                        new ReReadingAdvisor()
                )
                .build();
    }

    /**
     * AI基础对话，支持多轮对话记忆
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message,String chatId){
        //查询重写
        String rewrittenMessage = queryRewriter.doQueryRewriter(message);

        ChatResponse chatResponse = chatClient
                .prompt()
                //使用改写后的查询信息
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }

    record TravelReport(String title , List<String> suggestions){

    }

    /**
     * 结构化输出---AI旅游报告功能
     *
     * @param message
     * @param chatId
     * @return
     */
    public TravelReport doChatWithReport(String message,String chatId){
        TravelReport travelReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成旅游安排结果，标题为{用户名}的旅游安排报告，内容为规划列表")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10))
                .call()
                .entity(TravelReport.class);
        log.info("travelReport:{}",travelReport);
        return travelReport;
    }

    //知识库问答功能


    /**
     * RAG知识库进行对话
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message,String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10))
                //开启日志顾问，观察效果
                .advisors(new MyLoggerAdvisor())
                //本地RAG和云知识库开启一个就好了
                //应用本地RAG知识库进行问答
                .advisors(new QuestionAnswerAdvisor(travelAppVectorStore))
                //应用RAG检索增强服务（基于阿里云知识库服务进行问答）
//                .advisors(travelAppRagCloudAdvisor)
                //应用RAG检索增强服务（基于PGVector向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                //应用自定义RAG检索增强服务（文档查询器+上下文增强）
//                .advisors(
//                        TravelAppRagCustomAdvisorFactory.createTravelAppRagCustomAdvisorFactory(
//                                travelAppVectorStore,"钱"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}",content);
        return content;
    }

    //旅游规划大师调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * 旅游规划大师报告功能---支持调用工具
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .tools(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }


    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    /**
     * 旅游规划报告功能---调用MCP服务
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .tools(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    public Flux<String> doChatByStream(String message , String chatId){
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .stream()
                .content();
    }
}
