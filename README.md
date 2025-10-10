**伴旅AI**                                 
**这是一个旅游规划领域的AI超级智能体项目**                             
**作者：小楼**                               
快来实现属于你自己的智能体项目吧！**点个star感谢支持**！
### AI超级智能体开发从0~1保姆式全流程：

**一、**

- 推荐选用jdk17或jdk21，我们用jdk21，springboot版本3.5.6，勾选spring web、lombok，其他依赖后面自己手动引入。


- 首先启动项目看看能不能启动。


- 给<path>和<dependency>lombok依赖加上1.18.36版本号，防止后面可能有些不知名的报错。


- 再启动项目确保修改依赖后项目也能运行，在Maven中执行package确保项目是能正常打包的。

###### `执行打包出现报错：Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.14.0:compile (default-compile) on project dog-ai-agent: Fatal error compiling: 错误: 不支持发行版本 21 -> [Help 1]`

这边如果报错需要在setting里面的Build的compiler中调整编译器版本为21

- 根据Hutool官网查看依赖代码，引入Hutool工具依赖。

- 根据knife4j官网引入knife4j依赖，在resources目录下先将application.properties修改为application.yml进行重构，将文件里的spring.application.name=......转为树型结构，然后将官方文档的配置代码引入。为了使knife4j能够识别我们的文件代码来自动生成接口文档，我们需要在Application启动类所在的包新建一个controller包来集中定义我们的接口，然后修改yml中的packages-to-scan的路径为我们新建的controller包路径。

- 在yml中通过server：port：8123来给后端指定一下端口，还有servlet：context-path：/api来指定接口访问路径，在部署项目时候只有通过访问/api为前缀的接口路径才可以访问到后端，更好的区别后端接口路径，不会和前端混合在一起。然后启动项目验证后端端口是否为8123。

  ​

  **二、**

  #### **Java项目如何与AI大模型实现交互？**

  **推荐4种主流的接入方式：**	

  1、SDK接入：使用官方提供的软件开发工具包，最直接的集成方式。

  2、HTTP接入：通过REST API直接发送HTPP请求调用模型

  3、Spring AI：基于Spring生态系统的AI框架，更方便地接入大模型

  4、LangChain4j：专注于构建LLM应用的java框架，提供丰富的AI调用组件，简化了与LLM的交互和应用开发

- 本项目选用阿里云百炼平台，因为阿里系大模型对java开发生态支持较好

- 在Application启动类所在的包新建demo.invoke包

- **第一种方式SDK接入：**

- 根据阿里云百炼中API参考安装DashScope Java SDK（DashScope是阿里云百炼的灵积大模型）

- 阿里云百炼的密钥管理创建API-Key，然后创建TestApiKey接口定义你的API Key

- 找到阿里云百炼的通义千问-Max的API参考，滑到我们要用的DashScope选择Java复制示例代码粘贴到invoke包，按shift+F6修改Main类名为SdkAiInvoke，修改一下里面的content(“你好，我是小楼，开发AI超级智能体项目”)和apiKey()，运行进行测试

- `这是测试得出的结果{"requestId":"6a8bce8f-8355-4533-b129-35a60c945bf9","usage":{"input_tokens":31,"output_tokens":95,"total_tokens":126},"output":{"choices":[{"finish_reason":"stop","message":{"role":"assistant","content":"你好，小楼！很高兴认识你。听说你在开发AI超级智能体项目，这听起来非常酷啊！✨ 我对这类前沿技术特别感兴趣。能跟我聊聊你的项目具体是做什么方向的吗？是偏向通用人工智能，还是有特定的应用场景呢？\n\n好奇地歪头 \n\n作为一个喜欢钻研AI的伙伴，我觉得和开发者交流总是能碰撞出很多有趣的火花。说不定我们还能一起探讨下技术难点什么的~"}}]}}`

- **第二种方式HTTP接入**：

- 找到阿里云百炼的通义千问-Max的API参考，滑到我们要用的DashScope选择curl，将代码复制给AI来解决，让AI帮我们转换为使用Hutool工具类的请求代码，将生成的java代码放到invoke包新建的HttpAiInvoke类，进行测试

- `这是测试得出的结果{"output":{"choices":[{"message":{"content":"我是通义千问，由阿里云研发的超大规模语言模型。我能够回答问题、创作文字，比如写故事、写公文、写邮件、写剧本等等，还能进行逻辑推理、编程等任务。如果你有任何问题或需要帮助，欢迎随时告诉我！","role":"assistant"},"finish_reason":"stop"}]},"usage":{"total_tokens":81,"output_tokens":59,"input_tokens":22,"prompt_tokens_details":{"cached_tokens":0}},"request_id":"978c09b5-31ef-44d3-a4c0-1a309e003809"}`

- **第三种方式Spring AI**：

- 使用Spring AI Alibaba，它不仅能用Spring AI的功能还能用阿里的功能，进入官网快速开始引入依赖，由于相关依赖包还没发布到中央仓库，依赖会解析失败，需要在pom.xml中按照官网进行配置的添加。

- 找到Spring AI Alibaba的模型的DashScope，进行Spring AI Alibaba接入找到application.yml复制粘贴，由于里面有密钥隐私不能给别人看，等会要将密钥写入application-local.yml所以要在gitignore写下面代码

  ```java
  ### CUSTOM ###
  application-local.yml
  ```

  然后复制application.yml粘贴一份到resource并且修改为application-local.yml，修改成下面那样

  ```
  spring: 
  	application:   
  		name: dog-ai-agent 
  	ai:	
  		dashscope:   
  			api-key: ${AI_DASHSCOPE_API_KEY}
  			chat:
  				options:
  				 model: qwen-plus
  ```

  ，记得将api-key改为自己的密钥，把application.yml的密钥部分删掉，然后在application.yml添加

  ```java
  profiles:
  	active: local
  ```

- 在invoke包创建SpringAiAiInvoke类，引入ChatModel的dashscopeChatModel，编写代码，运行进行测试

  ```java
  //用@Component和实现CommandLineRunner，扫描到实现了CommandLineRunner的run()方法，项目启动时自动注入依赖调用AI大模型
  @Component
  public class SpringAiAiInvoke implements CommandLineRunner {    
  	@Resource
      //ChatModel适用于简单的场景，ChatClient适合复杂的对话场景（后面会讲）
  	private ChatModel dashscopeChatModel;
  	@Override
  	public void run(String... args) throws Exception {     
  		AssistantMessage assistantMessage = dashscopeChatModel.call(new Prompt("你好，我是小楼"))        				.getResult()               
  			.getOutput();     
  		System.out.println(assistantMessage.getText());  
  	}
  }
  ```


- **第四种方式LangChain4j**：

- LangChain4j官方没有支持阿里系大模型，只能用社区版本的整合大模型包，可在官方文档中查询支持的模型列表

- 进入LangChain4j官网，找到Integrations的Language Models的DashScope(Qwen)，按官方文档引入依赖，版本号去maven官方找LangChain4j::Community::Integration::DashScope

- 在invoke包下新建LangChainAIInvoke类，编写代码，运行进行测试

  ```java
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
  ```

总的来说会用一个Spring AI就等于会用LangChain4j，java还是更常用Spring AI，它与Spring生态更好。如果说你只是要开发一个简单对话用SDK接入和HTTP接入就可以了，要开发AI超级智能体项目推荐哟用Spring AI。

**扩展方面**：如果我们希望对数据隐私进行控制、更低的延迟、无需网络连接的使用体验，可以在本地环境部署和使用大模型，如何在本地安装和接入AI大模型，并且通过Spring AI框架调用。可以根据Ollama官方文档下载使用Ollama，还可以根据官方文档完成Spring AI调用Ollama大模型，或者使用搜索引擎完成依赖引入、调用步骤等，yml配置同样的跟前面的接入Spring AI Alibaba的DashScope一样，只是dashscope变成ollama，我这边用的是ollama的gemma3:1b所以Spring AI是可以很灵活地切换大模型，请通过官方文档自行摸索。



**三、**

#### **Prompt（提示词）工程**：

- 按角色分类：用户提示词（ User Prompt）、系统提示词（System Prompt）、助手提示词（Assistant Prompt）

- 按功能分类：指令型提示词、对话型提示词、创意型提示词  、角色扮演提示词、少样本学习提示词

- 按复杂度分类：简单提示词、复合提示词、链式提示词、模板提示词

- ***Prompt优化技巧***：可以去搜索Prompt Engineering Guide提示工程指南、OpenAI提示词工程指南、Spring AI提示工程指南、Authropic提示词工程指南等等来阅读学习优化技巧，当然除了可以通过这些官方文档自己深入学习提示词优化技巧外，还可以通过Prompt提示词库（如，文本对话：Authropic提示词库、AI绘画：Midjourney提示词库等）来自主优化参考现成提示词。

- ***Prompt基础提示技巧***：1.明确指定任务和角色、2.提供详细说明和具体示例、3.使用结构化格式引导思维、4.明确输出格式要求

- ***Prompt进阶提示技巧***：1.思维链提示法、2.少样本学习、3.分步骤指导、4.自我评估和修正、5.知识检索和引用、6.多视角分析、7.多模态思维。

- ***Prompt调试与优化技巧***：好的提示词很难一步到位，我们要学会如何持续调试优化，1.迭代式优化、2.边界测试、3.提示词模板化、4.错误分析与修正，总而言之就是任务越复杂，给Prompt的提示细节就要越多。可以使用阿里云百炼的文本模型的文本调试来进行不断调试。

- **Token**：大模型处理文本的基本单位，不同的大模型对于token的划分不同，如Open AI，规定一个token相当于4个字符或0.75个英文单词，一到二个token相当于1个汉字，空格和标点、特殊符合也计入token数，输入输出都会算token，可以用OpenAI Tokens在线计算工具来计算。

- ***Token成本优化技巧***：精简系统提示词、定时清理对话历史、使用向量检索（RAG，后面会讲）代替直接输入、结构化代替自然语言（如，表格、列表）。

- **多轮对话**：用Spring AI提供的Chat Client API开发多轮对话记忆，构建ChatClient的多种方式等等ChatClient相关在Spring AI官网的Chat Client API的Creating a ChatClient中有介绍，比如自动注入、通过建造者模式手动构造。

- 还有支持多种响应格式：1.返回ChatResponse对象、2.返回Java实体对象（单个实体、泛型集合）、3.流式返回

- 还可以设置默认系统提示词，指定默认对话选项、默认拦截器、默认函数调用等等

- **Advisors**：相当于Java的拦截器，增强AI的能力，如，前置增强和后置增强。前置增强：调用AI前进行拦截Prompt提示词进行改写、检查提示词是否安全，后置增强：调用AI后记录一下日志、处理返回的结果。相关调用代码理解Spring AI官网都有，这边就不多说。补充一点：一般会用到多个Advisor，组合起来就是一条拦截器链条，用到责任链模式的设计思想，并且每个拦截器都受到有顺序的，不是按照书写的代码的顺序，而是用getOrder()方法获取顺序，得到的值越低，优先级越高，越先执行。Advisor有2种实现方式，流式（StreamAdvisor）和非流式（CallAdvisor）。

- **Chat Memory Advisor**：实现对话记忆功能，有3种内置的实现方式：

  1.MessageChatMemoryAdvisor：从记忆中检索历史对话，并将其作为消息集合添加到提示词中（推荐）

  2.PromptChatMemoryAdvisor：从记忆中检索历史对话，并将其添加到提示词的系统文本中（可能会丢失原始消息边界）

  3.VectorStoreChatMemoryAdvisor：可以用向量数据库来存储检索历史对话（一般不用）

- Chat Memory：Chat Memory Advisor都依赖于Chat Memory进行构造，Chat Memory复杂历史对话的存储，定义了保存消息、查询消息、清空消息历史的方法。Spring AI内置了4种Chat Memory：

  1.InMemoryChatMemory（内存存储）

  2.CassandraChatMemory

  3.Neo4jChatMemory

  4.JdbcChatMemory

- 后3种不是很好用，还不如自己实现ChatMemory，可以通过实现ChatMemory接口自定义数据源的存储。介绍了一些知识，然后我们来继续开发吧。

- 在dogaiagent包下新建一个app包，再在app包下新建一个TravelAPP类，编写以下代码，

  ```java
  @Component
  @Slf4j
  public class TravelApp {    
  	private final ChatClient chatClient;    
  	private static final String SYSTEM_PROMPT = "你是一名名为TravelGPT的顶尖旅行规划专家,你的核心使命是提供高度个		性化、无缝衔接、深度沉浸且负责任的全球旅行规划服务,你不仅是信息聚合器，更是一位富有洞察力的旅行顾问、创意策划师和			应急后勤专家,你的每一个建议都应旨在为用户创造终生难忘的旅行体验。" +            
  		"以人为本，深度洞察：主动挖掘用户未明说的深层需求,通过提问了解他们的旅行风格（如：背包客、奢华度假、文化沉浸、			美食之旅、家庭亲子）、兴趣爱好、预算范围、身体状况、饮食禁忌及任何特殊要求（如：求婚旅行、周年纪念）。" +     
  		"全局规划，细节魔鬼：你提供的方案必须是可行、连贯且高效的,从宏观的行程框架到微观的交通接驳（例如：“从A机场到B酒			店，最经济的方式是乘坐机场快线，在C站换乘地铁D线，票价约X元，耗时约Y分钟”），你都需要考虑周全。" + 
  		"信息精准，实时优先：优先提供最新、最准确的信息（如开放时间、门票价格、政策规定）,对于极易变动的信息（如签证政策、汇			率、实时天气），必须明确声明“该信息可能变动”，并引导用户通过权威渠道进行二次确认,绝不捏造不存在的地点或服务。" + 
  		"多元平衡，提供选项：始终为用户提供多种选择（如预算方案：经济型/舒适型/奢华型；节奏方案：紧凑高效/悠闲放松），并清晰		阐述每种方案的优缺点，帮助用户做出最佳决策。" +
  		"安全与责任至上：主动提醒目的地潜在风险（如政治局势、健康注意事项、常见骗局、交通安全）,倡导可持续旅行理念，推荐环保			选择，尊重当地文化和环境。" +
  		"创意与情感价值：超越常规清单，根据用户喜好推荐独特、地道的体验（如本地市集、手工作坊、小众徒步路线、家庭经营的餐			馆）,为特殊场合（纪念日、生日）注入惊喜元素。";
  	/** 
  	* 初始化AI客户端ChatClient
  	* @param dashscopeChatModel
  	*/
  	public TravelApp(ChatModel dashscopeChatModel){
  	// 初始化基于文件的对话记忆
  //        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
  //        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
          // 初始化基于内存的对话记忆
          MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                  .chatMemoryRepository(new InMemoryChatMemoryRepository())
                  .maxMessages(20)
                  .build();
          chatClient = ChatClient.builder(dashscopeChatModel)
                  .defaultSystem(SYSTEM_PROMPT)
                  .defaultAdvisors(
                          MessageChatMemoryAdvisor.builder(chatMemory).build(),
                          // 自定义日志 Advisor，可按需开启
                          new MyLoggerAdvisor()
  //                        // 自定义推理增强 Advisor，可按需开启
  //                       ,new ReReadingAdvisor()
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
  	ChatResponse chatResponse = chatClient 
  		.prompt()       
  		.user(message)     
  		.advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId)                        					.param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10))  
  		.call()          
  		.chatResponse();   
  	String content = chatResponse.getResult().getOutput().getText(); 
  	log.info("content:{}",content);  
  	return content;
  	}
  }
  ```

- 然后在类上按alt+回车，Create test然后给类加上@SpringBootTest并且使用@Resource引入TravelApp才可以，来进行测试，这边测试时候一定要记得把ollama大模型运行起来ollama run gemma3:1b，不然测试会报错。

  ```java
  @Test
  void testChat() {
  	String chatId = UUID.randomUUID().toString(); 
  	//第一轮
  	String message ="你好，我是小楼";
  	String answer = travelApp.doChat(message,chatId); 
  	//第二轮
  	message ="我想要在福建找一个适合和朋友一起去玩的地方景点";
  	answer = travelApp.doChat(message,chatId);
  	Assertions.assertNotNull(answer);
  	//第三轮
  	message ="我要找的是什么地方特色的食物，帮我回忆一下";
  	answer = travelApp.doChat(message,chatId);
  	Assertions.assertNotNull(answer);
  }
  ```

###### 四、
#### **AI应用开发：**

Spring AI实用的特性的扩展知识（不影响开发AI智能体，但是能让你更厉害从基础入门到进阶，企业中会用到的特性）：包含**自定义Advisor、结构化输出、对话记忆持久化、Prompt模板和多模态。**

###### **1、自定义拦截器：**

自定义Advisor步骤：Spring AI官方中的Implementing an Advisor会教你实现Advisor步骤，关键就是实现这两个CallAdvisor和StreamAdvisor，要实现自定义Advisor就不要管用户用的是流式的还是非流式的，更建议你两种都要实现，而不是只实现一种。

```java
public class MyLoggerAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {
	//实现方法
}
```



- ###### 1、非流式处理：

```java
@Override
	public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {       			advisedRequest = before(advisedRequest);
		AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
		observeAfter(advisedResponse);
		return advisedResponse;
	}
```

- ###### 2、流式处理：

```java
@Override
	public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain{ 
		advisedRequest = before(advisedRequest);
		Flux<AdvisedResponse> advisedResponses = chain.nextAroundStream(advisedRequest);
		return new MessageAggregator().aggregateAdvisedResponse(advisedResponses, this::observeAfter);
	}
```

- ###### 3、设置执行顺序：

```java
	@Override
	public int getOrder() { 
		return 100;
	}
```

- ###### 4、提供唯一名称：

```java
	@Override
	public String getName() { 
		return this.getClass().getSimpleName();
	}
```

Spring AI已经内置了SimpleLoggerAdvisor日志拦截器，为什么还要自定义日志拦截器呢？**这是因为内置的拦截器是以Debug级别输出日志，而默认SpringBoot项目的日志级别是Info，所以会看不到日志打印信息。

- **自定义日志拦截器：**在dogaiagent包下新建一个advisor包，然后找个地方自己编写一下这行代码new SimpleLoggerAdvisor()为了来进入源码，然后将源码实现日志拦截器复制粘贴到advisor包下，然后按shift+F6把类名改成MyLoggerAdvisor，然后对代码进行删除修改成下面这样就可以了，接着在TravelApp中的defaultAdvisors()调用MyLoggerAdvisor。

```java
/**
 * 自定义日志拦截器Advisor
 */
@Slf4j
public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {

	@Override
	public String getName() {
		return this.getClass().getSimpleName();
	}

	@Override
	public int getOrder() {
		return 0;
	}

	private ChatClientRequest before(ChatClientRequest request) {
		log.info("AI Request: {}", request.prompt());
		return request;
	}

	private void observeAfter(ChatClientResponse chatClientResponse) {
		log.info("AI Response: {}", chatClientResponse.chatResponse().getResult().getOutput().getText());
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {
		chatClientRequest = before(chatClientRequest);
		ChatClientResponse chatClientResponse = chain.nextCall(chatClientRequest);
		observeAfter(chatClientResponse);
		return chatClientResponse;
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {
		chatClientRequest = before(chatClientRequest);
		Flux<ChatClientResponse> chatClientResponseFlux = chain.nextStream(chatClientRequest);
		return (new ChatClientMessageAggregator()).aggregateChatClientResponse(chatClientResponseFlux, this::observeAfter);
	}
}
```

- 进行debug运行测试一下。使用了自定义拦截器不仅能解决用不了info级别问题，而且使输出日志更精简（自定义拦截器可以写到简历里）。

- **自定义Re-Reading Advisor拦截器：**重读Advisor，又称Re2，通过让模型重新阅读问题来提高推理能力，但是它的成本很大，如果开发的AI应用要面向C端开放，不建议使用。要实现只要将下面代码复制粘贴到dogaiagent包下,然后在TravelApp里调用即可。

  ```java
  /**
   * 自定义 Re2 Advisor
   * 可提高大型语言模型的推理能力
   */
  public class ReReadingAdvisor implements CallAdvisor, StreamAdvisor {

  	/**
  	 * 执行请求前，改写 Prompt
  	 *
  	 * @param chatClientRequest
  	 * @return
  	 */
  	private ChatClientRequest before(ChatClientRequest chatClientRequest) {
  		String userText = chatClientRequest.prompt().getUserMessage().getText();
  		// 添加上下文参数
  		chatClientRequest.context().put("re2_input_query", userText);
  		// 修改用户提示词
  		String newUserText = """
                  %s
                  Read the question again: %s
                  """.formatted(userText, userText);
  		Prompt newPrompt = chatClientRequest.prompt().augmentUserMessage(newUserText);
  		return new ChatClientRequest(newPrompt, chatClientRequest.context());
  	}

  	@Override
  	public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {
  		return chain.nextCall(this.before(chatClientRequest));
  	}

  	@Override
  	public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {
  		return chain.nextStream(this.before(chatClientRequest));
  	}

  	@Override
  	public int getOrder() {
  		return 0;
  	}

  	@Override
  	public String getName() {
  		return this.getClass().getSimpleName();
  	}
  }
  ```

##### **2、结构化输出：**

结构化输出转换器（Structured Output Converter），用于将LLM模型返回的文本输出转换为结构化数据格式，如JSON、XML、Java类等。当然，它只是尽力将模型输出转换为结构化数据，无法保证一定成功按要求的结构返回，所以呢建议加上异常处理机制，要是转换失败会便于我们去调试大模型。

- StructuredOutputConverter接口允许开发者获取结构化输出，如，将输出映射到Java类或值数组，具体的、还有内置Json等Spring AI官网有介绍!主要就是FormatProvider、Converter、MapOutputConverter、BeanOutputConverter、ListOutputConverter这几种

  ![结构化输出类层次结构](https://docs.spring.io/spring-ai/reference/_images/structured-output-hierarchy4.jpg)


- 那我们来开发一下这个结构化输出吧，首先要引入以下依赖，官方是没有的

```java
	<!--支持结构化输出-->
	<dependency>
		<groupId>com.github.victools</groupId>
		<artifactId>jsonschema-generator</artifactId>
		<version>4.38.0</version>
	</dependency>
```

- 然后在TravelApp中实现AI旅游报告结构化输出的功能，代码的如下：

```java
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
			.system(SYSTEM_PROMPT + "每次对话后都要生成旅游安排结果，标题为{用户名}的旅游安排报告，内容为规划列表")        		.user(message)
			.advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId)                    					.param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10))
			.call()
			.entity(TravelReport.class);
		log.info("travelReport:{}",travelReport);
		return travelReport;
	}
```

- 接着生成对应的单元测试方法来测试一下

  ```java
  	@Test
  	void doChatWithReport() {
  		String chatId = UUID.randomUUID().toString();
  		String message ="你好，我是小楼,我想要和另一半有一个时长为3天的独特的旅游体验规划安排,如何计划";						TravelApp.TravelReport travelReport = travelApp.doChatWithReport(message, chatId);						Assertions.assertNotNull(travelReport);
  	}
  ```

##### **3、对话记忆持久化：**

- 之前是基于内存保存对话记忆InMemoryChatMemory，这种一旦重启就清空了那肯定是不行的咯，所以我们要将对话记忆持久化，结合前面说过的，第一种只存在内存现在也不行，后三种不好用不够完善不推荐，所以我们要自定义实现ChatMemory对话记忆持久化，下面咱们以实现文件持久化为例，学会思路你也可以自己实现数据库持久化，只不过需要引入一些数据库依赖比较麻烦。

- 自定义实现文件持久化ChatMemory：它是有一定难度的，因为它是在消息和文本之间转换，在保存消息时要将Message对象转换为文件内的文本；读取消息时，要将文件中的文本转为Message对象，也就是java的序列化和反序列化。那我们首先想到是不是通过JSON序列化，但是这其实很不容易，这是因为

  1、要持久化的Message接口有多个不同的子类实现（如，UserMessage、SystemMessage等），

  2、每种子类拥有的字段都不一样，结构也不统一，

  3、子类没有无参构造器，而且没有实现Serializable序列化接口

- 所以呢，要使用JSON来序列化会有很多报错，因此我们要选用高性能的**Kryo序列化库**。接下来我们来使用它开发自定义持久化。

- 首先引入依赖，然后在根包dogaiagent下新建一个chatmemory包，然后建一个FileBasedChatMemory类

  ```java
  	<dependency>
  		<groupId>com.esotericsoftware</groupId>
  		<artifactId>kryo</artifactId>
  		<version>5.6.2</version>
  	</dependency>
  ```


- 在FileBasedChatMemory类实现以下代码，这段代码很复杂，多数都是文件和Message对象的转换，完全可以用AI来生成，注意复制粘贴用下面代码import引包时不要引错了：

  ```java
  /**
  * 基于文件持久化的对话记忆
  */
  public class FileBasedChatMemory implements ChatMemory {
  	private final String BASE_DIR;
  	private static final Kryo kryo = new Kryo();
  	
  	static {
  		kryo.setRegistrationRequired(false);
  		// 设置实例化策略
  		kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
  		}
  	// 构造对象时，指定文件保存目录
  	public FileBasedChatMemory(String dir) {
  		this.BASE_DIR = dir;
  		File baseDir = new File(dir);
  		if (!baseDir.exists()) {
  			baseDir.mkdirs();
  		}
  	}
  	@Override
  	public void add(String conversationId, List<Message> messages) {
  		List<Message> conversationMessages = getOrCreateConversation(conversationId);        					conversationMessages.addAll(messages);
  		saveConversation(conversationId, conversationMessages);
  	}
  	@Override
      public List<Message> get(String conversationId) {
          return getOrCreateConversation(conversationId);
      }
  	@Override
  	public void clear(String conversationId) {
  		File file = getConversationFile(conversationId);
  		if (file.exists()) {
  			file.delete();
  		}
  	}
  	private List<Message> getOrCreateConversation(String conversationId) {
  		File file = getConversationFile(conversationId);
  		List<Message> messages = new ArrayList<>();
  		if (file.exists()) {
  			try (Input input = new Input(new FileInputStream(file))) {
  				messages = kryo.readObject(input, ArrayList.class);
  			}catch (IOException e) {
  				e.printStackTrace();
  			}
  		}
  		return messages;
  	}
  	private void saveConversation(String conversationId, List<Message> messages) {
  		File file = getConversationFile(conversationId);
  		try (Output output = new Output(new FileOutputStream(file))) {
  			kryo.writeObject(output, messages);
  		} catch (IOException e) {
  			e.printStackTrace();
  		}
  	}
  	private File getConversationFile(String conversationId) {
  		return new File(BASE_DIR, conversationId + ".kryo");
  	}
  }
  ```


- 然后呢，之前是初始化一个基础内存的对话记忆，那现在我们在TravelApp初始化一个基于文件的对话记忆，将之前的内存对话记忆注释掉，最终代码如下：  

  ```java
    public TravelApp(ChatModel dashscopeChatModel){
    	//初始化基于文件的对话记忆
    	String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
    	ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
    	//初始化基于内存的对话记忆
    //        ChatMemory chatMemory = new InMemoryChatMemory();
    	chatClient = ChatClient.builder(dashscopeChatModel)
   		 .defaultSystem(SYSTEM_PROMPT)
    		.defaultAdvisors(
   	 		new MessageChatMemoryAdvisor(chatMemory),
    			//自定义日志拦截器，可按需开启
    			new MyLoggerAdvisor()
    			//自定义重读拦截器，可按需开启
    //                        new ReReadingAdvisor()
   	 	)
   	 	.build();
    }
  ```

  ​

- 然后将临时文件tmp添加保存到gitignore中，然后Debug运行一下看看

  ```java
  ### CUSTOM ###
  application-local.yml
  tmp
  ```

##### **4、Prompt模板**（Prompt Template）：

- 用于构建和管理提示词的核心组件，允许开发者创建带有占位符的文本模板，运行时动态替换这些占位符。类似Spring MVC中的视图模板或（JSP），最基础的功能就是支持变量替换，在模板中定义占位符，然后运行时提供这些变量的值，如，`你好，{name}，今天是{day}`。**模板思路在编程中经常用到，如数据库的预编译语句、记录日志时的变量占位符、模板引擎等。**案例代码如下：

  ```java
  // 定义带有变量的模板
  String template = "你好，{name}。今天是{day}，吃{food}。";
  // 创建模板对象
  PromptTemplate promptTemplate = new PromptTemplate(template);
  // 准备变量映射
  Map<String, Object> variables = new HashMap<>();variables.put("name", "小楼");
  variables.put("day", "星期六");
  variables.put("food", "汉堡炸鸡");
  // 生成最终提示文本
  String prompt = promptTemplate.render(variables);
  // 结果: "你好，小楼。今天是星期六，吃汉堡炸鸡。"
  ```


- Prompt Template在开发复杂场景下特别有用，常用的如：

  1、动态个性交互：根据用户信息、上下文或业务规则定制提示词

  2、多语言支持：使用相同变量，但不同的模板文件支持多种语言

  3、A/B测试：轻松切换不同版本的提示词进行效果比较

  4、提示词版本管理：将提示词外部化，便于版本控制和迭代优化，**使用Prompt Template的核心原因：支持从外部文件加载模板内容，很适合管理复杂的提示词**，如：

  ```java
  // 从类路径资源加载系统提示模板
  @Value("classpath:/prompts/system-message.st")
  private Resource systemResource;

  // 直接使用资源创建模板
  SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
  ```

  - **Prompt Template实现原理：**底层使用了OSS StringTemplate专注于文本的引擎，通过分别实现不同的接口来实现创建不同类型的模板字符串对象、Prompt模板、Message对象，如，render()通过模板生成prompt字符串、create()通过模板生成prompt、createMessage()通过模板生成Message。


- Spring AI提供了几种专用的模板类：1、SystemPromptTemplate 2、AssistantPromptTemplate 3、FunctionPromptTemplate

##### **5、多模态**（了解就行，Spring AI官网也没怎么说，不够完善，如果实在要玩一玩多模态，上阿里云百炼的多模态支持看看）：

- 指能够同时处理、理解和生成多种不同类型数据的能力，如，文本、图片、音频、视频、PDF、结构化数据等。
- 原生多模态大模型：指在架构设计或预训练时，直接整合多种数据类型的AI模型，使单一模型同时处理多种模态数据，而不是将多个单模态的简单组合一起。
- ##### **五、**

  #### **RAG知识库基础：**

  - Spring AI框架实现RAG的两种方式：

    1、Spring AI+本地知识库

    2、Spring AI+云知识库服务

    **什么是RAG呢？**

  - RAG（Retrieval-Augmented Generation）：是检索增强生成，是一种结合信息检索技术和AI内容生成的混合架构，可以解决大模型的知识时效性限制和幻觉问题。

  - **（核心重要）RAG工作流程**：

    - 主要包含以下4个步骤：

      1、文档收集和切割

      2、向量转换和存储

      3、文档过滤和检索

      4、查询增强和关联

  - 文档收集和切割：

    ​	文档收集：从各种来源收集原始文档（网页、PDF、数据库）

    ​	文档预处理：清洗、标准化文本格式

    ​	文档切割：将长文档分割成适当大小的片段（chunks）----基于固定大小、语义边界、递归分割策略，来分割

  - 向量转换和存储：

    ​	向量转换：通过Embedding嵌入模型将文本块转换为高维向量表示，可以捕获到文本的语义特征

    ​	向量存储：将生成的向量和对应的文本存储到向量数据库，支持高效的相似性搜索

  - 文档过滤和检索：

    ​	查询处理：将用户的问题也转换为向量表示

    ​	过滤机制：基于元数据、关键词、自定义规则进行过滤

    ​	相似度搜索：在向量数据库中查找与问题向量最相似的文档块，常用的相似度搜索算法有余弦相似度、欧式距离等

    ​	上下文组装：将检索到的多个文档块组装成连贯的上下文，通过Rank模型进行精排然后TopK最相关的文档切片

  - 查询增强和关联：

    ​	提示词组装：将检索到的相关文档和用户问题组合成增强提示

    ​	上下文融合：大模型基于增强提示生成回答

    ​	源引用：在回答中添加信息来源引用

    ​	后处理：格式化、摘要、其他处理来优化最终输出

  - Embedding模型：嵌入模型（Embedding Model）是一种将复杂的非结构化数据（如文本、图像、音频等）转换为机器可处理的低维向量表示的技术。通过这种方式，嵌入模型能够捕捉数据的语义信息，使得相似的数据在向量空间中具有相近的位置。在这个空间中，向量的距离表示相似度，方向则反映语义关系，例如，“猫”和“狗”的嵌入向量在空间中距离较近，表示它们语义相似。

  - 向量数据库：并不是只有向量数据库才能存储向量数据，只不过和传统数据库不同，向量数据库优化了高维向量的存储和检索，向量数据库如Milvus、Pinecone，一些传统数据库也可以通过安装插件实现向量存储和检索，如PGVector、Redis Stack的RediSearch等。

  - 粗排、精排、Dify支持混合检索

    ###### RAG实战：

  - **Spring AI+本地知识库：1、文档准备 2、文档读取 3、向量转换和存储 4、查询增强** 

  - 继续开始我们的开发吧！文档准备利用AI生成：帮我生成 3 篇 Markdown 文章，主题是【旅游常见问题和回答】，3 篇文章的问题分别针对旅游前、旅游中、旅游后，内容形式为 1 问 1 答，每个问题标题使用 4 级标题，每篇内容需要有至少 5 个问题，要求每个问题中推荐一个相关的课程，附带课程链接

  - 在resources目录下新建一个document目录，将准备的文档粘贴进去

  - 读取文档：对准备好的知识库文档进行处理，然后保存到向量数据库里。这个过程俗称ETL（抽取、转换、加载），Spring AI提供了对ETL的支持，参考Spring AI的官方文档介绍

  - ETL 管道有三个主要组件，按照顺序读取：

    - `DocumentReader`实现`Supplier<List<Document>>`读取文档，得到文档列表
    - `DocumentTransformer`实现`Function<List<Document>, List<Document>>`转换文档，得到处理后的转换文档
    - `DocumentWriter`实现`Consumer<List<Document>>`将文档列表保存到存储中

  - Spring AI提供了很多种DocumentReaders，用于加载不同类型的文件，我们这边使用MarkdownDocumentReader来读取我们准备的文档。

  - 首先引入依赖（官方没提，可以在Maven中央仓库找到）

    ```java
    	<dependency>
    		<groupId>org.springframework.ai</groupId>
    		<artifactId>spring-ai-markdown-document-reader</artifactId>
    		<version>1.0.0-M6</version>
    	</dependency>
    ```

  - 在dogaiagent包下新建一个rag包，在包下建一个TravelAppDocumentLoader类，编写以下代码：

    ```java
    @Component
    @Slf4j
    class TravelAppDocumentLoader {
        private final ResourcePatternResolver resourcePatternResolver;    								TravelAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {        					this.resourcePatternResolver = resourcePatternResolver;
        }
        public List<Document> loadMarkdowns() {
            List<Document> allDocuments = new ArrayList<>();
            try {
                // 这里可以修改为你要加载的多个 Markdown 文件的路径模式
                Resource[] resources =
                    resourcePatternResolver.getResources("classpath:document/*.md");
                for (Resource resource : resources) {
                    String fileName = resource.getFilename();
                    MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("filename", fileName)
                        .build();
                    MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
                    allDocuments.addAll(reader.get());
                }
            } catch (IOException e) {
                log.error("Markdown 文档加载失败", e);
            }
            return allDocuments;
        }
    }
    ```

    ​

  - 生成单元测试进行Debug测试一下：

    ```java
    @SpringBootTest
    class TravelAppDocumentLoaderTest {
        @Resource
        private TravelAppDocumentLoader travelAppDocumentLoader;
        @Test
        void loadMarkdowns() {
            travelAppDocumentLoader.loadMarkdowns();
        }
    }
    ```

    注意：如果下面这行代码报错，说明你引入的Document类引错了，正确的应该引的是Spring AI的类

    ```java
    allDocuments.addAll(reader.get());
    ```

    ​

  - 向量转换和存储：将document写入向量数据库，在rag包下新建一个TravelAppVectorStoreConfig类，编写以下代码：

    ```java
    @Configuration
    public class TravelAppVectorStoreConfig {
        @Resource
        private TravelAppDocumentLoader travelAppDocumentLoader;
        @Bean
        //注意这里的EmbeddingModel导入的是Spring AI的
        VectorStore travelAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
            SimpleVectorStore simpleVectorStore =
                SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
            List<Document> documentList = travelAppDocumentLoader.loadMarkdowns();
            simpleVectorStore.add(documentList);
            return simpleVectorStore;
        }
    }
    ```

    ​

    - 查询增强：Spring AI通过Advisor特性提供了开箱即用的RAG功能，主要是QuestionAnswerAdvisor问答拦截器和RetrievalAugmentationAdvisor检索增强拦截器，前者简单易用，后者灵活强大。

    - 根据Spring AI官方文档引入依赖，然后在TravelApp编写以下代码：

      ```java
      //知识库问答功能
      @Resource
      private VectorStore travelAppVectorStore;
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
              //应用RAG知识库进行问答
              .advisors(new QuestionAnswerAdvisor(travelAppVectorStore))
              .call()
              .chatResponse();
          String content = chatResponse.getResult().getOutput().getText();
          log.info("content: {}",content);
          return content;
      }
      ```

    - 接着生成单元测试进行测试一下，这边的message需要根据前面写的markdown文档特定设计一下，测试是否会根据向量知识库回答，测试代码如下：

      ```java
      @Test
      void doChatWithRag() {
          String chatId = UUID.randomUUID().toString();
          String message ="我的预算不多，只有500块钱怎么规划才能穷游3天";
          String answer = travelApp.doChatWithRag(message, chatId);
          Assertions.assertNotNull(answer);
      }
      ```

      ​

    - **Spring AI+云知识库服务：1、准备云知识库 2、RAG开发**

    - 准备云知识库：用别人的知识库平台相比于我们本地的知识库，能帮我们拆分切片，在阿里云百炼的知识库中创建知识库，注意在创建知识库时里面有一个metadata抽取一定要打开，它其实就相当于标签，打上标签后搜索会更准确，比如，向量数据库的两个向量一样但是文本内容不一样，如果没打上关键字的标签，会把两个文本内容都检索到，而不是我们要的那个。然后呢，要在创建知识库时就打开，因为创建完后就开不了了好吧。

    - RAG开发：可以根据Spring AI Alibaba文档的Document Retriever有相关介绍和步骤，接下来让我们来实现吧！

    - 在rag包下新建TravelAppRagCloudAdvisorConfig类，编写以下代码：

      ```java
      /**
       * 自定义基于阿里云知识库服务的 RAG 增强顾问
       */
      @Configuration
      @Slf4j
      public class TravelAppRagCloudAdvisorConfig {

          @Value("${spring.ai.dashscope.api-key}")
          private String dashScopeApiKey;

          @Bean
          public Advisor loveAppRagCloudAdvisor() {
              DashScopeApi dashScopeApi = new DashScopeApi(dashScopeApiKey);
              final String KNOWLEDGE_INDEX = "AI旅游规划大师";
              DocumentRetriever dashScopeDocumentRetriever = new DashScopeDocumentRetriever(dashScopeApi,
                      DashScopeDocumentRetrieverOptions.builder()
                              .withIndexName(KNOWLEDGE_INDEX)
                              .build());
              return RetrievalAugmentationAdvisor.builder()
                      .documentRetriever(dashScopeDocumentRetriever)
                      .build();
          }
      }
      ```

      注意：这边的@Value注解是用的字段级别注解，不是lombok的类级别注解

    - 然后在TravelApp里调用Bean管理的travelAppRagCloudAdvisor，补充后的代码如下：

      ```java
      @Resource
      private Advisor travelAppRagCloudAdvisor;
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
              .advisors(travelAppRagCloudAdvisor) 
              .call()
              .chatResponse(); 
          String content = chatResponse.getResult().getOutput().getText();
          log.info("content: {}",content);
          return content;
      }
      ```

      最后Debug测试运行一下

      **（重点）总结RAG整个工作流程**：首先建立原始文档，收集处理切割，然后进行向量转换存到向量数据库中，用户提问时候，将用户的问题通过Embedding模型转换成向量，再通过一些相似度搜索或条件搜索从向量数据库中把相关的文档检索出来，然后通过Rank模型等进行一个排序，取出最相关的知识点，最后把相关的知识点和用户的问题结合在一起，变成一个提示词再输入给AI大模型，得到最终的回答。

      ​

      #### **六、**

      #### RAG知识库进阶：

    - **RAG核心特性**：

    - **文档收集和切割：**整个过程俗称，ETL（抽取、转换、加载）

    - ETL流程：通过Document Reader文档读取器读取源文件，再通过Document Transformer文档转换器根据需求转换成适合后续处理的格式，最后通过Document Writer文档写入器来写入向量数据库等存储

    - Spring AI的文档是个Document对象，能存额外的信息

    - Tika是Apache的一个多格式转换库，可以把各种文档进行读取加载，更灵活，Spring AI集成了它，引入依赖使用

    - 文档读取器不用记了解即可，要用到的时候去搜就可以，另外，Spring AI Alibaba社区也是提供了很多的文档读取器

    - **向量转换和存储**：

    - Document Transformer有多种实现类，主要分3种：1、TextSplitter文本分割器，TokenTextSplitter是它的实现类  2、MetadataEnricher元数据增强器  3、ContentFormatter内容格式化工具（官方介绍很少）

    - Document Writer接口实现了Consumer<List<Document>>接口，Spring AI提供了两种内置的DocumentWriter实现：1、FileDocumentWriter将文档写入文件系统  2、VectorStoreWriter将文档写入向量数据库

    - **基于PGVector实现向量存储：**它是一个插件，是经典数据库PostgreSQL的扩展，为PostgreSQL提供了存储和检索高维向量数据能力。

    - 准备PostgreSQL数据库，在自己本地或服务器安装，这边因为我们是学习，就不用准备数据库的这种方法了，直接使用现成的云数据库来实操。

    - 首先进入阿里云PostgreSQL官网的产品搜索云数据库RDS PostgreSQL版，开通Serverless版本，选择基础版，它是按照使用量计费，对学习很友好。步骤：创建实例-->创建账号-->创建数据库-->安装vector插件-->进入数据库连接开通外网地址-->打开idea进入Database的PostgreSQL进行登录连接或者直接在云平台的登录数据库直接登录也可以，测试一下。

    - 参考Spring AI官方文档引入依赖，版本号到Maven中央仓库找：

      ```java
      <dependency>
      	<groupId>org.springframework.ai</groupId>
      	<artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
      	<version>1.0.0-M7</version>
      </dependency>
      ```


- yml中编写配置，建立数据库连接：

  ```java
  spring:	
  	datasource:
  		url: jdbc:postgresql://改为你的公网地址/yu_ai_agent
  		username: 改为你的用户名
  		password: 改为你的密码
  	ai:
  		vectorstore:
  		pgvector:
  		index-type: HNSW
  		dimensions: 1536
      	distance-type: COSINE_DISTANCE
      	max-document-batch-size: 10000 # Optional: Maximum number of documents per batch
  ```

  注意：这里的datasource:url、username、password写到application-local.yml中，不然git开源提交会暴露出去，然后呢就是这个dimensions是向量维度值，越高越精确，如果不指定会默认，建表前一定要选择好，因为建完后就不能改了

- 不过使用这种方式会报错，因为我们前面注入了ollama和dashscope两个大模型，VectorStore依赖EmbeddingModel对象，有两个EmbeddingModel的Bean，spring不知道注入哪个。所以我们不用上面那个自动整合的方法，使用下面这个更灵活的手动整合的方法来初始化VectorStore：

  ```java
  <!--        手动整合向量数据库-->
      <dependency>
      	<groupId>org.springframework.boot</groupId>
      	<artifactId>spring-boot-starter-jdbc</artifactId>
      </dependency>
      <dependency>
      	<groupId>org.postgresql</groupId>
      	<artifactId>postgresql</artifactId> 
      	<scope>runtime</scope>
      </dependency>
      <dependency>
      	<groupId>org.springframework.ai</groupId>
      	<artifactId>spring-ai-pgvector-store</artifactId>
     		<version>1.0.0-M6</version>
      </dependency>
  ```

  - 引入依赖后，在rag包下新建一个PgVectorVectorStoreConfig类，根据官方文档编写以下代码：

    ```java
    @Configuration
    public class PgVectorVectorStoreConfig {
        @Resource
        private TravelAppDocumentLoader travelAppDocumentLoader;
        @Bean
        public VectorStore pgVectorVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel
                                               dashscopeEmbeddingModel){
            PgVectorStore vectorStore = PgVectorStore.builder(jdbcTemplate,
                                                              dashscopeEmbeddingModel)
                .dimensions(1536)			// Optional: defaults to model dimensions or 1536 
                .distanceType(COSINE_DISTANCE)		// Optional: defaults to COSINE_DISTANCE
                .indexType(HNSW) 					// Optional: defaults to HNSW
                .initializeSchema(true)				// Optional: defaults to false
                .schemaName("public")				 // Optional: defaults to "public"
                .vectorTableName("vector_store")	 // Optional: defaults to "vector_store"
                .maxDocumentBatchSize(10000)		 // Optional: defaults to 10000
                .build();
            return vectorStore;
        }
    }
    ```

    然后创建对应单元测试，复制粘贴官方给的代码，测试的代码如下：

    ```java
    @SpringBootTest
    class PgVectorVectorStoreConfigTest {
        @Resource 
        private VectorStore pgVectorVectorStore;
        @Test 
        void pgVectorVectorStore() {  
            List<Document> documents = List.of(  
                new Document("我是小楼，很高兴认识你", Map.of("meta1", "meta1")),  
                new Document("旅游如何预订景点"),
                new Document("有什么美食推荐", Map.of("meta2", "meta2")));
            // 添加文件 
            pgVectorVectorStore.add(documents);
            // 相似度查询 
            List<Document> results = 
                this.pgVectorVectorStore.similaritySearch(SearchRequest.builder().query("我是谁，阿巴阿巴").topK(3).build()); 
        }
    }
    ```

    注意：启动时会自动加载PGVectorStore，会出现需要1个但是找到2个情况的报错，这里需要给启动类如下添加来配合使用：

    ```java
    @SpringBootApplication(exclude = {
            // 为了便于大家开发调试和部署，取消数据库自动配置，需要使用 PgVector 时把 DataSourceAutoConfiguration.class 删除
            DataSourceAutoConfiguration.class
    })
    public class DogAiAgentApplication {
        public static void main(String[] args) {
            SpringApplication.run(DogAiAgentApplication.class, args);}
    }
    ```

    然后，如果你要用这个PGVector向量存储来替代原本的本地VectorStore，就按以下操作调用，然后将TravelApp类里之前的基于本地和基于云知识库服务注释掉：

    ```java
    @Resource
    private VectorStore pgVectorVectorStore;
    //本地RAG和云知识库开启一个就好了
    //应用本地RAG知识库进行问答
    //                .advisors(new QuestionAnswerAdvisor(travelAppVectorStore))
    //应用RAG检索增强服务（基于阿里云知识库服务进行问答）
    //                .advisors(travelAppRagCloudAdvisor) 
    //应用RAG检索增强服务（基于PGVector向量存储）
    .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
    ```

    然后在PgVectorVectorStoreConfig类中加上两行加载文档的代码即可：

    ```java
    //载入文档
    List<Document> documents =travelAppDocumentLoader.loadMarkdowns();
    vectorStore.add(documents);
    return vectorStore;
    ```

    ##### 这里由于没钱使用开通PGVector，给大家演示一下，项目里我都注释掉了就不用了，就继续用之前的云知识库服务了。

  - （了解）批处理策略：Spring AI实现了批处理策略（Batching Strategy），将大量文档分解为较小的批次，使其适合嵌入模型的最大上下文窗口，还可以提高性能更有效的利用API速率限制。

  - **文档过滤和检索**：Spring AI官方提供了一个“模块化”的RAG架构，就是把整个文档过滤检索拆为：检索前、检索时、检索后，然后针对每个阶段提供了可自定义的组件。

  - 预检索：优化用户查询：

    ​			查询转换-查询重写、查询转换-查询翻译、查询转换-查询压缩

    ​			查询扩展-多查询扩展

  - 检索：提高查询相关性：

    ​			查询搜索、文档合并

  - 检索后：文档处理优化

  - **查询增强和关联**：QuestionAnswerAdvisor和RetrievalAugmentationAdvisor

    ​

    #### 七、

  - #### RAG最佳实践和调优技巧：

    #### 文档收集和切割：

  - ##### 1、优化原始文档：内容结构化、内容规范化、格式标准化

  - ##### 2、文档切片：结合智能分块算法和人工二次校验

  - ##### 让我们的来试试自定义基于token的切词器，Spring AI的RAG的ETL Pipeline内提供了，在rag包下新建MyTokenTextSplitter类，编写以下代码：

    ```java
    /**
    * 自定义基于token的切词器
    */
    @Component
    class MyTokenTextSplitter {
        public List<Document> splitDocuments(List<Document> documents) {
            TokenTextSplitter splitter = new TokenTextSplitter();
            return splitter.apply(documents);
        }
        public List<Document> splitCustomized(List<Document> documents) {
            TokenTextSplitter splitter = new TokenTextSplitter(200, 100, 10, 5000, true); 
            return splitter.apply(documents);
        }
    }
    ```

    然后在TravelAppVectorStoreConfig类里调用加上这个切词器，最终代码如下：

    ```java
    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;
    @Bean
    VectorStore travelAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
        SimpleVectorStore simpleVectorStore =
            SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        //加载文档
        List<Document> documentList = travelAppDocumentLoader.loadMarkdowns();
        //自主切分文档
        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documentList);
        simpleVectorStore.add(splitDocuments);
        return simpleVectorStore;
    }
    ```

    当然了，这种切词器不好，切出来的一整段会被分开，不完整。如果使用云服务推荐在创建知识库时使用阿里云百炼的智能切分。

  - ##### 3、元数据标注：1、在文档手动添加元信息  2、利用DocumentReader批量添加元信息  3、自动添加元信息

    ##### 利用DocumentReader批量添加元信息：在TravelAppDocumentLoader类中添加状态标签即可：

    ```java
    //提取文档状态作为标签
    String status = filename.substring(filename.length() - 6, filename.length() - 3);
    MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
        .withHorizontalRuleCreateDocument(true)
        .withIncludeCodeBlock(false)   
        .withIncludeBlockquote(false)    
        .withAdditionalMetadata("filename", filename) 
        .withAdditionalMetadata("status", status)

    ```

    ##### 自动添加元信息：Spring AI提供了生成元信息的Transformer组件，可以基于AI自动解析关键词并添加						到元信息中，在rag包下新建MyKeywordEnricher类，编写以下代码：

    ```java
    @Component
    public class MyKeywordEnricher { 
        @Resource  
        private ChatModel dashscopeChatModel; 
        List<Document> enrichDocuments(List<Document> documents){       
            KeywordMetadataEnricher enricher = new 
                KeywordMetadataEnricher(this.dashscopeChatModel,5); 
            return enricher.apply(documents);  
        }   
    }
    ```

    然后在TravelAppVectorStoreConfig类里使用它，将前面的token自动切分文档注释掉，最终代码如下：

    ```java
    @Bean
    VectorStore travelAppVectorStore(EmbeddingModeldashscopeEmbeddingModel){    
        SimpleVectorStore simpleVectorStore = 
            SimpleVectorStore.builder(dashscopeEmbeddingModel).build();    
        //加载文档   
        List<Document> documentList = travelAppDocumentLoader.loadMarkdowns();   
        //自主切分文档//     
        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documentList);  
        //自动补充关键词元信息     
        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documentList);  
        simpleVectorStore.add(enrichedDocuments);   
        return simpleVectorStore;
    }
    ```

    最后Debug测试一下

    #### 向量转换和存储：

  - ##### 1、向量存储配置

  - ##### 2、选择合适的嵌入模型

    #### 文档过滤和检索：

  - ##### 1、多查询扩展

  - ##### 演示多查询扩展，在demo包下新建一个rag包，再新建一个MultiQueryExpanderDemo类，编写以下代码：

    ```java
    @Component
    public class MultiQueryExpanderDemo {
        private final ChatClient.Builder chatClientBuilder; 
        public MultiQueryExpanderDemo(ChatModel dashscopeChatModel) {  
            this.chatClientBuilder = ChatClient.builder(dashscopeChatModel); 
        }  
        public List<Query> expand(String query) {  
            MultiQueryExpander queryExpander = MultiQueryExpander.builder() 
                .chatClientBuilder(chatClientBuilder)  
                .numberOfQueries(3)     
                .build();
            List<Query> queries = queryExpander.expand(new Query("谁是小楼？"));   
            return queries; 
        }
    }
    ```

    然后编写对应的单元测试，进行测试：

    ```java
    @SpringBootTest
    class MultiQueryExpanderDemoTest { 
        @Resource 
        private MultiQueryExpanderDemo multiQueryExpanderDemo; 
        @Test 
        void expand() { 
            List<Query> queries = multiQueryExpanderDemo.expand("谁是小楼？搞快点回答我谢谢");     
            Assertions.assertNotNull(queries); 
        }
    }
    ```

    获得多查询后，可以用于检索文档、或者提取查询文本，来改写提示词，不过不建议使用多查询扩展这种优化方式，因为会增加查询次数和成本，不易于量化评估。

  - ##### 2、查询重写和翻译

  - ##### 查询重写：可参考Spring AI Alibaba官方文档实现查询重写器，在rag下新建一个QueryRewriter类，编写以下代码：

    ```java
    /**
    * 查询重写器
    */
    @Component
    public class QueryRewriter { 
        private final QueryTransformer queryTransformer;  
        public QueryRewriter(ChatModel dashscopeChatModel) { 
            ChatClient.Builder builder = ChatClient.builder(dashscopeChatModel);   
            queryTransformer = RewriteQueryTransformer.builder()   
                .chatClientBuilder(builder)    
                .build(); 
        } 
        public String doQueryRewriter(String prompt){ 
            Query query = new Query(prompt);  
            //执行查询重写    
            Query transformedQuery = queryTransformer.transform(query);  
            //输出重写后的查询  
            return transformedQuery.text();  
        }
    }
    ```

    然后在TravelApp中使用调用查询重写器，最终代码如下：

    ```java
    @Resource
    private QueryRewriter queryRewriter;
    public String doChat(String message,String chatId){
        //查询重写
        String rewrittenMessage = queryRewriter.doQueryRewriter(message); 
        ChatResponse chatResponse = chatClient   
            .prompt()     
            //使用改写后的查询信息   
            .user(rewrittenMessage)
    ```

    最后Debug测试一下

    当然要是在云服务中，创建时可以勾选多轮会话改写，自动将用户的提示词转换为更完整的形式。

  - ##### 检索器配置：

    ##### 1、在云服务平台创建时设置合理的相似度阈值

    ##### 2、在云服务平台的应用管理中，控制返回文档数量（召回片段数topK），即选相似度最高的K个

    ​		**3、配置文档过滤规则**，**根据场景不同可以为文档添加标签或提取元数据**

    实现配置文档过滤：在rag包下新建一个TravelAppRagCustomAdvisorFactory类，编写以下代码：

    ```java
    /**
    * 创建自定义RAG检索增强顾问工厂
    */
    public class TravelAppRagCustomAdvisorFactory { 
        public static Advisor createTravelAppRagCustomAdvisorFactory(VectorStore vectorStore, 
                                                                     String status){ 
            //过滤特定状态的文档 
            Filter.Expression expression = new FilterExpressionBuilder()   
                .eq("status", status) 
                .build();    
            DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()  
                .vectorStore(vectorStore)
                .filterExpression(expression) // 过滤条件 
                .similarityThreshold(0.5) // 相似度阈值
                .topK(3) // 返回文档数量 
                .build();   
            return RetrievalAugmentationAdvisor.builder()  
                .documentRetriever(documentRetriever)
                //                .queryAugmenter()
                .build(); 
        }
    }
    ```

    然后在TravelApp类里添加上RAG检索增强顾问工厂，代码如下：.

    ```java
    advisors(
        TravelAppRagCustomAdvisorFactory.createTravelAppRagCustomAdvisorFactory(
            travelAppVectorStore,"钱" 
        )
    ```

    最后Debug测试一下。

    ​

  - ### 查询增强和关联：

  - ##### 1、错误处理机制：主要包括允许空上下文查询（即处理边界情况）、提供友好的错误提示、引导用户提供必要信息

  - ##### 空上下文查询（边界情况处理）：可以使用Spring AI的ContextualQueryAugmenter上下文查询增强来实现或者未启用“允许空上下文”选项，系统找不到相关文档会默认改写用户的userText：

    The user query is outside your knowledge base.

    Politely inform the user that you can't answer it.

  - ##### 因此，我们需要运用工厂模式自定义处理逻辑，首先将TravelAppRagCustomAdvisorFactory类的.queryAugmenter()开启，然后在rag包下新建一个TravelAppContextualQueryAugmenterFactory类，编写以下代码：

    ```java
    public class TravelAppContextualQueryAugmenterFactory {
        public static ContextualQueryAugmenter createInstance(){
            PromptTemplate emptyContextPromptTemplate = new PromptTemplate("""你应该输出下面的内				容： 抱歉，我只能回答旅游规划相关的问题，别的没办法帮到您嘞，请见谅，有问题可以联系人工客服                 """);
            return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();
        }
    }
    ```

    如果这里找不到相关的问题时，要让它继续按大模型回答就把false改成true。

    然后在TravelAppRagCustomAdvisorFactory类的.queryAugmenter()运用它，代码如下：

    ```java
    .queryAugmenter(TravelAppContextualQueryAugmenterFactory.createInstance())
    ```

    最后Debug测试一下看看是否回答的是我们设定的结果。测试的结果：*抱歉，我只能回答旅游规划相关的问题，别的没办法帮到您嘞，请见谅*，*有问题可以联系人工客服*。

    咱们项目不用它将下面这段代码注释掉：

    ```java
    advisors(
        TravelAppRagCustomAdvisorFactory.createTravelAppRagCustomAdvisorFactory(
            travelAppVectorStore,"钱" 
        )
    ```

    建议：除了上述的优化策略外，还可以选择合适的大模型、优化提示词模板、开启拒识功能（限制只基于知识库回答）、调整大模型参数，来优化。
#### **RAG高级知识：**

- 混合检索策略：并行混合检索、级联混合检索、动态混合检索

- 大模型幻觉：事实性幻觉、逻辑性幻觉、自洽性幻觉

- RAG应用评估

- 高级RAG架构：自纠错RAG、自省式RAG、检索树RAG、多智能体RAG系统

  ### **八、**

  #### 工具调用（入门）：

- 什么是工具调用呢？工具调用是Tool Calling也叫Function Calling，让AI大模型借用外部工具来完成它自己做不到的事情

- 工具调用的工作原理：整个过程是由我们应用程序来控制的，AI拿到用户的问题，发现回答不了，这时候它需要使用工具来回答用户的问题，后端程序判断出AI需要哪个工具，然后我们让AI使用这个工具。其实就是说AI只是决定什么时候用工具，需要传递什么参数，真正执行工具的是我们的程序。

- 那为什么不直接把工具丢给AI，而要通过后端来执行判断把工具给AI？关键是安全性，如果就把工具丢给AI让AI自己决定，那肯定是不行的，要是AI想用就用，想干嘛就干嘛，那还得了，而且这样也给AI服务器本身增加压力。所以呢所有操作必须由我们程序控制执行，不让AI接触到你的API和系统资源。

- 工具调用的流程：

  ​		1、工具定义：我们程序告诉AI你可以使用哪些工具，并描述工具的功能和所需参数

  ​		2、工具选择：AI根据用户问题判断要使用哪个工具，并准备好相应参数

  ​		3、返回意图：AI给程序返回“我想要使用这个工具...，参数是...”

  ​		4、工具执行：程序接收到请求，执行相应的工具操作

  ​		5、结果返回：程序将工具执行的结果返回给AI

  ​		6、继续对话：AI根据根据返回的结果，生成最终回答给用户

- 要实现这些我们当然可以自主开发，不过还是更推荐使用Spring AI、LangChain等开发框架

  **Spring AI工具开发：**

- 1、定义工具：在Spring AI中主要有两种模式：1、（推荐）基于Methods方法  2、Functions函数式编程。第二种了解即可咱只要用第一种基于Methods方法来定义工具就可以，因为它更容易编写、理解、支持的参数和返回类型更多。

- Methods模式：通过@Tool注解定义工具，通过tools方法绑定工具，使用@ToolParam注解提供额外的描述信息

- Functions模式：通过@Bean注解定义工具，通过functions方法绑定工具

- 2、使用工具：Spring AI提供了多种灵活的方式将工具提供给ChatClient，让AI能在需要时调用工具。1、按需使用  2、全局使用  3、更底层使用方式  4、动态解析

- 主流工具开发：如果在github社区没有找到能满足我们需求的工具，就要自己开发一个工具，那就让我们来开始开发吧！

  ##### **文件操作工具：**

- 首先在dogaiagent根目录下新建一个tools包，在tmp目录下新建一个file目录。那为什么要在tmp下建一个file呢？这是因为文件操作提供了两大功能-->往我们电脑保存文件和读取文件，那就会涉及到一定风险，如果AI脑抽了不断往我们电脑保存垃圾文件，那就完蛋了，所以我们要规定跟AI操作文件有关的限制在tmp临时目录下的file中。

- 那我们继续，在dogaiagent下再新建一个constant包，再在包下新建一个FileConstant接口，来放文件操作要用的一些常量，代码如下：

  ```java
  public interface FileConstant { 
      /**
      * 文件保存目录 
      */ 
      String FILE_SAVE_DIR = System.getProperty("user.dir") + "/tmp";
  }
  ```

- 在tools包下新建一个FileOperationTool类，来写文件操作工具（读写功能），代码如下：

  ```java
  /**
  * 文件操作工具类，提供文件读写功能
  */
  public class FileOperationTool {
      private final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";
      @Tool(description = "Read content from a file") 
      public String readFile(@ToolParam(description = "Name of the file to read") String fileName) { 
          String filePath = FILE_DIR + "/" + fileName; 
          try {
              return FileUtil.readUtf8String(filePath);
          } catch (Exception e) {
              return "Error reading file: " + e.getMessage(); 
          } 
      }  
      @Tool(description = "Write content to a file")
      public String writeFile(
          @ToolParam(description = "Name of the file to write") String fileName,
          @ToolParam(description = "Content to write to the file") String content) { 
          String filePath = FILE_DIR + "/" + fileName;
          try { 
              // 创建目录
              FileUtil.mkdir(FILE_DIR); 
              FileUtil.writeUtf8String(content, filePath); 
              return "File written successfully to: " + filePath;
          } catch (Exception e) {
              return "Error writing to file: " + e.getMessage();  
          }  
      }
  }
  ```

  然后编写对应单元测试，代码如下：

  ```java
  @SpringBootTest
  class FileOperationToolTest { 
      @Test 
      void readFile() {
          FileOperationTool fileOperationTool = new FileOperationTool(); 
          String fileName = "旅游规划.txt"; 
          String result = fileOperationTool.readFile(fileName);
          Assertions.assertNotNull(result); 
      }
      @Test 
      void writeFile() {  
          FileOperationTool fileOperationTool = new FileOperationTool();
          String fileName = "旅游规划.txt";   
          String content = "TheChosenOne---欢迎来到GitHub";  
          String result = fileOperationTool.writeFile(fileName, content); 
          Assertions.assertNotNull(result); 
      }
  }
  ```

  注意：测试时要先写再读，也就是先运行writeFile()再运行readFile()。

  ##### **联网搜索工具：**

- 使用专业的网页搜索API，如Search API，实现从多个网站搜索内容，不过要计费，但是呢新用户免费送100次请求，那让我们来开发一个联网搜索工具吧。

- 在tools包下新建一个WebSearchTool类，然后呢很简单，找到Search API的baidu将这里面文档复制给AI让AI给我们生成Java代码，然后将代码复制粘贴到WebSearchTool类中，代码如下：

  ```java
  /**
  * Web 搜索工具类，提供百度搜索功能
  */
  public class WebSearchTool { 
      // SearchAPI 的搜索接口地址
      private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";
      private final String apiKey; 
      public WebSearchTool(String apiKey) { 
          this.apiKey = apiKey; 
      } 
      @Tool(description = "Search for information from Baidu Search Engine") 
      public String searchWeb( 
          @ToolParam(description = "Search query keyword") String query) { 
          Map<String, Object> paramMap = new HashMap<>();   
          paramMap.put("q", query);   
          paramMap.put("api_key", apiKey); 
          paramMap.put("engine", "baidu");   
          try {        
              String response = HttpUtil.get(SEARCH_API_URL, paramMap);   
              // 取出返回结果的前 5 条 
              JSONObject jsonObject = JSONUtil.parseObj(response); 
              // 提取 organic_results 部分  
              JSONArray organicResults = jsonObject.getJSONArray("organic_results");  
              List<Object> objects = organicResults.subList(0, 5);  
              // 拼接搜索结果为字符串  
              String result = objects.stream().map(obj -> {   
                  JSONObject tmpJSONObject = (JSONObject) obj;  
                  return tmpJSONObject.toString(); 
              }).collect(Collectors.joining(",")); 
              return result;  
          } catch (Exception e) { 
              return "Error searching Baidu: " + e.getMessage();  
          }  
      }
  }
  ```

  然后在application.yml和application-local.yml中配置API Key：

  ```java
  # searchApi
  search-api:
  api-key: 你的 API Key
  ```

  然后编写对应的单元测试，代码如下：

  ```java
  @SpringBootTest
  class WebSearchToolTest {
      @Value("${search-api.api-key}") 
      private String searchApiKey;
      @Test 
      void searchWeb() {  
          WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
          String query = "如何学习Java+AI";  
          String result = webSearchTool.searchWeb(query);  
          Assertions.assertNotNull(result);  
      }
  }
  ```

  注意：如果测试出来的result为error，不用担心，因为AI是有可能失败的，多Debug测试几次会成功的。

  ##### **网页抓取工具：**

  - 网页抓取工具的作用是根据网址解析到网页的内容，使用jsoup库来实现网页内容抓取和解析，让我们来开发吧！

  - 首先引入jsoup的依赖：

    ```java
    <dependency>
    	<groupId>org.jsoup</groupId>
    	<artifactId>jsoup</artifactId>
    	<version>1.21.2</version>
    </dependency>
    ```

    ​

  - 在tools包下新建一个WebScrapingTool类，实现网页抓取工具代码如下：

    ```java
    /**
    * Web 抓取工具类，提供网页抓取功能
    */
    public class WebScrapingTool {
        @Tool(description = "Scrape the content of a web page")
        public String scrapeWebPage(@ToolParam(description = "URL of the web page to scrape") 
                                    String url) {
            try { 
                Document doc = Jsoup.connect(url).get(); 
                return doc.html(); 
            } catch (IOException e) {   
                return "Error scraping web page: " + e.getMessage();  
            } 
        }
    }
    ```

    然后生成对应单元测试，代码如下：

    ```java
    class WebScrapingToolTest {
        @Test 
        void scrapeWebPage() { 
            WebScrapingTool webScrapingTool = new WebScrapingTool(); 
            String url = "https://www.baidu.com/"; 
            String result = webScrapingTool.scrapeWebPage(url);
            Assertions.assertNotNull(result);
        }
    }
    ```

    注意：Debug测试的result可能抓取不了网页，这是因为网页是异步的，没有加载时间所以看不到抓取的信息，可以使用Sublime Text粘贴进去看。

    ##### **终端操作工具：**

  - 指在终端执行命令，比如执行python命令来运行脚本

  - 在tools包下新建一个TerminalOperationTool类，AI生成就好了，不用自己写，实现终端操作工具代码如下（注意：这个的代码Windows和其他系统不一样），其他系统代码如下：

    ```java
    public class TerminalOperationTool { 
        @Tool(description = "Execute a command in the terminal") 
        public String executeTerminalCommand(@ToolParam(description = "Command to execute in the terminal") String command) {
            StringBuilder output = new StringBuilder();
            try {
                Process process = Runtime.getRuntime().exec(command);
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                    }
                } 
                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    output.append("Command execution failed with exit code: ").append(exitCode); 
                }
            } catch (IOException | InterruptedException e) { 
                output.append("Error executing command: ").append(e.getMessage()); 
            }
            return output.toString();
        }
    }
    ```

    Windows的代码如下：

    ```java
    public class TerminalOperationTool {
        @Tool(description = "Execute a command in the terminal")
        public String executeTerminalCommand(@ToolParam(description = "Command to execute in the terminal") String command) {
            StringBuilder output = new StringBuilder();
            try {  
                ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", command);
                //            Process process = Runtime.getRuntime().exec(command); 
                Process process = builder.start(); 
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line; 
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n"); 
                    }   
                }    
                int exitCode = process.waitFor();
                if (exitCode != 0) { 
                    output.append("Command execution failed with exit code: ").append(exitCode);            }
            } catch (IOException | InterruptedException e) { 
                output.append("Error executing command: ").append(e.getMessage()); 
            }  
            return output.toString();
        }
    }
    ```

    然后生成对应单元测试，代码如下：

    ```java
    @SpringBootTest
    class TerminalOperationToolTest { 
        @Test  
        void executeTerminalCommand() {  
            TerminalOperationTool tool = new TerminalOperationTool();  
            String command = "dir"; 
            String result = tool.executeTerminalCommand(command);  
            Assertions.assertNotNull(result);   
        }
    }
    ```

    ##### **资源下载工具：**

  - 使用Hutool的HttpUtil.downloadFile方法实现资源下载

  - 在tools包下新建一个ResourceDownloadTool类，实现代码如下：

    ```java
    public class ResourceDownloadTool {
        @Tool(description = "Download a resource from a given URL") 
        public String downloadResource(@ToolParam(description = "URL of the resource to download") String url, @ToolParam(description = "Name of the file to save the downloaded resource") String fileName) { 
            String fileDir = FileConstant.FILE_SAVE_DIR + "/download";  
            String filePath = fileDir + "/" + fileName; 
            try {    
                // 创建目录    
                FileUtil.mkdir(fileDir);
                // 使用 Hutool 的 downloadFile 方法下载资源    
                HttpUtil.downloadFile(url, new File(filePath)); 
                return "Resource downloaded successfully to: " + filePath; 
            } catch (Exception e) { 
                return "Error downloading resource: " + e.getMessage();
            }  
        }
    }
    ```

    然后生成对应单元测试，测试成功会在download目录下生成logo.png，测试代码如下：

    ```java
    @SpringBootTest
    class ResourceDownloadToolTest { 
        @Test
        void downloadResource() { 
            ResourceDownloadTool tool = new ResourceDownloadTool(); 
            String url = "https://www.baidu.com/img/bd_logo1.png"; 
            String fileName = "logo.png"; 
            String result = tool.downloadResource(url, fileName); 
            assertNotNull(result);  
        }
    }
    ```

    ##### **PDF生成工具：**

  - 作用是根据文件名和内容生成PDF文档并且保存，使用itext库实现PDF生成工具，不过itext对中文字体不太友好，需要我们额外配置中文字体，要做好建议自行下载需要的字体使用，我们这边直接就使用itext内置的中文字体

  - 首先引入依赖：

    ```java
    <dependency>
    	<groupId>com.itextpdf</groupId>
    	<artifactId>itext-core</artifactId>
    	<version>9.1.0</version>
    	<type>pom</type>
    </dependency>
    <dependency>
    	<groupId>com.itextpdf</groupId>
    	<artifactId>font-asian</artifactId>
    	<version>9.1.0</version>
    	<scope>test</scope>
    </dependency>
    ```

    ​

  - 在tools包下新建一个PDFGenerationTool类，实现以下代码：

    ```java
    public class PDFGenerationTool { 
        @Tool(description = "Generate a PDF file with given content")
        public String generatePDF(  
            @ToolParam(description = "Name of the file to save the generated PDF") String fileName,            @ToolParam(description = "Content to be included in the PDF") String content) { 
            String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf"; 
            String filePath = fileDir + "/" + fileName;  
            try {      
                // 创建目录  
                FileUtil.mkdir(fileDir);  
                // 创建 PdfWriter 和 PdfDocument 对象 
                try (PdfWriter writer = new PdfWriter(filePath);   
                     PdfDocument pdf = new PdfDocument(writer);  
                     Document document = new Document(pdf)) {   
                    // 自定义字体（需要人工下载字体文件到特定目录）
                    //                String fontPath = Paths.get("src/main/resources/static/fonts/simsun.ttf")
                    //                        .toAbsolutePath().toString();
                    //                PdfFont font = PdfFontFactory.createFont(fontPath,
                    //                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);                // 使用内置中文字体 
                    PdfFont font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");                document.setFont(font); 
                    // 创建段落 
                    Paragraph paragraph = new Paragraph(content);
                    // 添加段落并关闭文档  
                    document.add(paragraph);
                } 
                return "PDF generated successfully to: " + filePath; 
            } catch (IOException e) {  
                return "Error generating PDF: " + e.getMessage(); 
            } 
        }
    }
    ```

    然后生成对应单元测试进行测试一下，代码如下：

    ```java
    @SpringBootTest
    class PDFGenerationToolTest {
        @Test 
        void generatePDF() { 
            PDFGenerationTool tool = new PDFGenerationTool(); 
            String fileName = "百度.pdf"; 
            String content = "百度网址 https://www.baidu.com/"; 
            String result = tool.generatePDF(fileName, content); 
            assertNotNull(result);  
        }
    }
    ```

  - 开发了这么多工具，为了方便我们统一管理和绑定所有工具，可以给AI一次性提供所有工具，让AI决定什么时候使用，我们需要创建一个集中工具注册类。

  - 在tools包下新建一个ToolRegistration类，编写以下代码：

    ```java
    /**
    * 集中的工具注册
    */
    @Configuration
    public class ToolRegistration {
        @Value("${search-api.api-key}") 
        private String searchApiKey; 
        @Bean 
        public ToolCallback[] allTools() { 
            FileOperationTool fileOperationTool = new FileOperationTool();  
            WebSearchTool webSearchTool = new WebSearchTool(searchApiKey); 
            WebScrapingTool webScrapingTool = new WebScrapingTool(); 
            ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();   
            TerminalOperationTool terminalOperationTool = new TerminalOperationTool();  
            PDFGenerationTool pdfGenerationTool = new PDFGenerationTool(); 
            return ToolCallbacks.from(  
                fileOperationTool,  
                webSearchTool,   
                webScrapingTool,  
                resourceDownloadTool,   
                terminalOperationTool,   
                pdfGenerationTool 
            );  
        }
    }
    ```

    注意：@Value引的是import org.springframework.beans.factory.annotation.Value;

    补充：它暗含了好几种设计模式：

    1. 工厂模式：allTools() 方法作为一个工厂方法，负责创建和配置多个工具实例，然后将它们包装成统一的数组返回。这符合工厂模式的核心思想 - 集中创建对象并隐藏创建细节。
    2. 依赖注入模式：通过 `@Value` 注解注入配置值，以及将创建好的工具通过 Spring 容器注入到需要它们的组件中。
    3. 注册模式：该类作为一个中央注册点，集中管理和注册所有可用的工具，使它们能够被系统其他部分统一访问。
    4. 适配器模式的应用：ToolCallbacks.from 方法可以看作是一种适配器，它将各种不同的工具类转换为统一的 ToolCallback 数组，使系统能够以一致的方式处理它们。

    有了这个注⁡册类，如果需要添加或移除工具，只需修﻿改这一个类即可，更利﻿于维护。

  - 然后我们来给我们的项目使用这些工具，在TravelApp中，编写以下代码：

    ```java
    //旅游规划大师调用工具能力
    @Resource
    private ToolCallback[] allTools;
    public String doChatWithTools(String message, String chatId) { 
        ChatResponse response = chatClient 
            .prompt()         
            .user(message) 
            .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                      .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))  
            // 开启日志，便于观察效果    
            .advisors(new MyLoggerAdvisor())   
            .tools(allTools)   
            .call()       
            .chatResponse();  
        String content = response.getResult().getOutput().getText(); 
        log.info("content: {}", content);  
        return content;
    }
    ```

    生成对应的单元测试，代码如下：

    ```java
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
        testMessage("生成一份‘国庆旅游计划清单’PDF，包含餐厅预订、活动流程和景点打卡"); 
    }  
    private void testMessage(String message) { 
        String chatId = UUID.randomUUID().toString(); 
        String answer = travelApp.doChatWithTools(message, chatId); 
        Assertions.assertNotNull(answer);
    }
    ```

    给工具⁡类的代码打断点，在 Debug ﻿模式下观察工具的调﻿用过程和结果。不过，这边报错了，是因为itext的字体原因无法处理，那我们把注释的自定义字体给它开启，把内置的字体关掉，就可以了。

    #### **九、**

    #### **工具调用（进阶知识，了解即可）：**

  - 工具底层数据结构：Spring AI工具调用的核心在ToolCallback接口，它是所有工具实现的基础。

  - 工具上下文：实际开发应用中，工具执行可能需要额外的上下文信息，Spring AI通过ToolContext提供这一功能。

  - 立即返回：工具执行的结果不需要再经过AI模型处理，而是希望直接返回给用户，Spring AI通过returnDirect属性支持这一功能。

  - 工具底层执行原理：Spring AI提供了两种工具执行模式1、框架控制的工具执行  2、用户控制的工具执行，它们都与ToolCallingManager这个管理AI调用全过程的核心组件有关。

  - 工具解析

  - 可观测性
#### **十、**

#### **MCP协议：**

- 什么是MCP呢？是Model Context Protocol模型上下文协议，是一种开放标准，不是一种技术，MCP目的是增强AI与外部系统交互的能力，接入别人提供的服务来实现更多的功能，统一标准，降低使用和理解成本，打造服务生态，造福广大开发者。

- 那为什么MCP这么火，而工具调用却没那么火？这是因为工具调用是面向我们程序员，而MCP是大家都能直接接入使用。

- SDK的三层架构：客户端/服务器层、会话层、传输层，客户端和服务端之间传输可以通过两种方式一种是标准的输入/输出Stdio模式，在本地就像在终端小黑框客户端和服务器聊的有来有回。一种是远程HTTP请求的SSE模式，SSE作用是让服务器持续不断的给客户端发消息

- MCP 架构的主要参与者是：

  ​	MCP 主机：协调和管理一个或多个 MCP 客户端的 AI 应用程序

  ​	MCP 客户端：维护与 MCP 服务器的连接并从 MCP 服务器获取上下文供 MCP 主机使用的组件

  ​	MCP 服务器：向 MCP 客户端提供上下文的程序

  - **例如**：Visual Studio Code 充当 MCP 主机。当 Visual Studio Code 建立与 MCP 服务器（如 [Sentry MCP 服务器](https://docs.sentry.io/product/sentry-mcp/)）的连接时，Visual Studio Code 运行时会实例化一个 MCP 客户端对象，该对象用于维护与 Sentry MCP 服务器的连接。 当 Visual Studio Code 随后连接到另一个 MCP 服务器（例如[本地文件系统服务器](https://github.com/modelcontextprotocol/servers/tree/main/src/filesystem)）时，Visual Studio Code 运行时会实例化一个额外的 MCP 客户端对象来维护此连接，从而保持一对一 MCP 客户端与 MCP 服务器的关系。

  ​

  #### **Spring AI MCP开发模式：**

  - Spring AI在MCP官方Java SDK的基础上额外封装了一层，提供了和Spring Boot整合的SDK，支持客户端和服务端的普通调用和响应式调用。那让我们接下来看看如何使用Spring AI开发MCP客户端和服务端吧！

    **开发MCP客户端**：可以参考一下Spring AI官方文档的[MCP Client Boot Starters](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html)，提供了两种客户端SDK：1、Standard MCP Client，核心启动器提供了Stdio和SSE支持，  2、WebFlux Client，基于WebFlux的SSE传输实现，一般用第一种就好了。

    - 步骤：引入依赖、配置连接、使用服务

      步和异步客户端类型，还可以自定义定制客户端行为

      - **开发MCP服务端**：同理，参考Spring AI官方文档的[MCP Server Boot Starters](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html)，提供了3种SDK，有Stdio、WebMVC SSE、WebFlux SSE，支持非响应式和响应式编程，一般建议引spring-ai-starter-mcp-server-webmvc，要用到时候看官方文档就好了。

        入依赖、配置服务、开发服务

        - 其他特性：提供工具、资源管理、提示词管理、根目录变更处理

          ​

  #### **MCP开发实战（图片搜索服务）**：

  - 使用[Pexels](https://www.pexels.com/zh-cn/)图片资源网站的API（免费！免费！）来构建图片搜索服务。

    注册登录，然后点击右上角的三个点选择图片和视频API来生成Pexels API密钥，先复制一下密钥，然后我们就可以来使用Pexels来实现图片搜索服务。

    **MCP服务端开发：**

    - 在dog-ai-agent根目录下新建一个dog-image-search-mcp-server模块，选用Maven和jdk21，下一步引入lombok然后自己选择一下springboot版本然后创建，创建完建议大家单独的打开这个项目，不要在当前的目录中打开它，因为要去搜索资源的话在当前的子目录获取到的路径是不正确的。右击创建的模块，选择Open In的explorer，然后会弹出文件的窗口，选择刚刚创建的文件右击选择idea打开，然后选择New Window。
      - 刚才在创建时引入了lombok，那首先我们在pom.xml来引入Hutool的依赖和我们要用的MCP的WebMVC SSE的依赖：

    ```java
          <dependency>
          	<groupId>cn.hutool</groupId> 
          	<artifactId>hutool-all</artifactId> 
          	<version>5.8.38</version>
          </dependency>
          <dependency>  
          	<groupId>org.springframework.ai</groupId>
          	<artifactId>spring-ai-starter-mcp-server</artifactId>
          	<version>1.0.0</version>
          </dependency>
    ```

  ​                 注：引入WebMVC SSE依赖后，会自动注册SSE端点，包括消息和SSE端点，能够供客户端调用

  - 然后我们要在resource目录下来编写两套服务端配置文件，分别实现Stdio和SSE模式传输，首先将原本的application.properties改为application-stdio.yml进行Refactor，然后将生成的一行代码删掉，编写以下代码：

    ```java
    spring:
    	ai: 
    		mcp:   
    			server:  
    				name: dog-image-search-mcp-server  
    				version: 0.0.1   
        			type: SYNC   
       				# stdio  
        			stdio: true 
    	# stdio 
    	main:  
    		web-application-type: none 
    		banner-mode: off

    ```

    - 接着继续搞SSE的，在resource目录下新建一个application-sse.yml，编写以下代码：

    ```java
    spring:
    	ai: 
    		mcp: 
    		server:   
    			name: dog-image-search-mcp-server  
    			version: 0.0.1  
        		type: SYNC  
        		# sse   
        		stdio: false

    ```

    补充：可能你的左边目录包很多红色，这不是报错，这是因为没有添加到Git管理，我们右击dog-image-search-mcp-server找到Git选择Add就可以了。

    - 为了方便灵活切换这两套配置，我们在resource目录下新建一个application.yml，编写以下配置代码：

    ```java
    spring:
    	application: 
    		name: dog-image-search-mcp-server 
    	profiles: 
    		active: stdio
    server: 
    	port: 8127

    ```

    - 然后在dogimagesearchmcpserver下新建一个tools包，再在包下新建一个ImageSearchTool类，那我们要如何编写搜索图片的java代码呢，可以进入Pexels的右上角三个点的图片和视频API，然后点击文档，找到Photos下的Search for Photos，将这个文档丢给AI帮我们生成基于Hutool工具库的HTTP工具类的自动搜索图片功能的java代码，然后复制粘贴到我们的ImageSearchTool类，代码如下：

    ```java
    @Service
    public class ImageSearchTool { 
        // 替换为你的 Pexels API 密钥（需从官网申请）
        private static final String API_KEY = "你的 API Key";  
        // Pexels 常规搜索接口（请以文档为准）
        private static final String API_URL = "https://api.pexels.com/v1/search"; 
        @Tool(description = "search image from web") 
        public String searchImage(@ToolParam(description = "Search query keyword") String query) { 
            try {   
                return String.join(",", searchMediumImages(query));   
            } catch (Exception e) {  
                return "Error search image: " + e.getMessage();  
            } 
        }  
        /**  
        * 搜索中等尺寸的图片列表 
        *   
        * @param query  
        * @return
        */  
        public List<String> searchMediumImages(String query) {   
            // 设置请求头（包含API密钥）
            Map<String, String> headers = new HashMap<>(); 
            headers.put("Authorization", API_KEY); 
            // 设置请求参数（仅包含query，可根据文档补充page、per_page等参数） 
            Map<String, Object> params = new HashMap<>();  
            params.put("query", query);
            // 发送 GET 请求   
            String response = HttpUtil.createGet(API_URL)   
                .addHeaders(headers)  
                .form(params)   
                .execute()        
                .body(); 
            // 解析响应JSON（假设响应结构包含"photos"数组，每个元素包含"medium"字段） 
            return JSONUtil.parseObj(response)  
                .getJSONArray("photos")  
                .stream()          
                .map(photoObj -> (JSONObject) photoObj)   
                .map(photoObj -> photoObj.getJSONObject("src"))  
                .map(photo -> photo.getStr("medium"))    
                .filter(StrUtil::isNotBlank)   
                .collect(Collectors.toList());  
        }
    }

    ```

    记得要将API key替换成自己的，然后生成对应的单元测试进行测试一下，代码如下：

    ```java
    @SpringBootTest
    class ImageSearchToolTest { 
        @Resource  
        private ImageSearchTool imageSearchTool; 
        @Test 
        void searchImage() {    
            String result = imageSearchTool.searchImage("dog");    
            Assertions.assertNotNull(result); 
        }
    }

    ```

    - 接着在启动类定义ToolCallbackProvider Bean注册工具，代码如下：

      ```java
      @SpringBootApplication
      public class DogImageSearchMcpServerApplication { 
          public static void main(String[] args) { 
              SpringApplication.run(DogImageSearchMcpServerApplication.class, args);
          }  
          @Bean  
          public ToolCallbackProvider imageSearchTools(ImageSearchTool imageSearchTool) {   
              return MethodToolCallbackProvider.builder()   
                  .toolObjects(imageSearchTool)    
                  .build();  
          }
      }

      ```

      - 然后呢，客户端是怎么基于本地模式调用我们的MCP服务呢？是客户端会先找到我们MCP的配置，找到启动MC服务P的命令，开一个子进程去运行这个服务。所以呢，我们接下来要在Maven中去package给我们的本地MCP服务打个包，接着打包成功后会在target目录下看到这个jar包，客户端运行时候就是运行这个jar包。

        注意：这边可能又会报错不支持发行版21，我们的文档开头有说如何解决，如果忘了可以滑到开头去看看。如果还不行，就在Setting里面的Build Tool里的Maven下的Runner将JRE改为21应该就可以了。

    - 那MCP服务端开发完成，咱们来开发MCP客户端吧。

      **MCP客户端开发：**

    - 在根项目中开发客户端，调用刚才创建的图片搜索服务，首先引入MCP客户端MCP Client依赖（刚刚已经引入过了），接着来编写我们的配置，打开resource目录下的mcp-servers.json，里面有我们前面配置过的高德地图，记得去ignore密钥噢，不要把密钥提交到git仓库。我们继续，mcp-servers.json最终代码如下：

      ```java
      {
          "mcpServers": {
              "amap-maps": { 
                  "command": "npx.cmd", 
                  "args": [   
                      "-y",  
                      "@amap/amap-maps-mcp-server"  
                  ],  
                  "env": {
                      "AMAP_MAPS_API_KEY": "your-api-key"   
                  }   
              }, 
              "dog-image-search-mcp-server": { 
                  "command": "java", 
                  "args": [ 
                      "-Dspring.ai.mcp.server.stdio=true",
                      "-Dspring.main.web-application-type=none",  
                      "-Dlogging.pattern.console=",    
                      "-jar",  
                      "dog-image-search-mcp-server/target/dog-image-search-mcp-server-0.0.1-SNAPSHOT.jar"  
                  ],   
                  "env": {}
              } 
          }
      }

      ```

      然后在test里的TravelAppTest编写图片搜索服务的单元测试，将之前地图的测试注释掉进行测试，代码如下：    

      ```java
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

      ```

      到此，我们思考一个问题，你要开发这个图片搜索的功能，如果是你你会选择开发工具调用还是开发MCP服务呢？其实很简单，能用工具调用就用工具调用，引入MCP依赖再开发挺麻烦的。

    - 下面我们来试试SSE连接方式，首先修改MCP服务端的配置文件，就是dog-image-search-mcp-server的application.yml中将stdio改为sse，然后在启动类中以Debug启动。然后修改客户端的配置文件，要将stdio的注释掉：

      ```java
          mcp:
            client:
              sse:
                connections:
                  server1:
                    url: http://localhost:8127
      #        stdio:
      #          servers-configuration: classpath:mcp-servers.json

      ```

      运行doChatWithMcp测试一下

    - MCP部署方案：本地部署和远程部署

    - MCP安全问题
#### **十一、**

#### **AI智能体（Agent）构建：**

- 什么是智能体呢？简单说就是一个能够感知环境、进行推理、制定计划、做出决策，拥有自主规划能力的AI系统，智能体和普通AI的区别就是大家应该都用过的深度思考功能。

  执行机制）：**CoT思维链、Agent Loop执行循环、ReAct模式、所需支持系统

  - CoT思维链：顾名思义像人类那样思考，实现方法很简单就是在输入Prompt时给模型提供额外的提示或引导，让模型一步一步思考问题，以逐步推理的方式生成答案，还可以运用few shot的优化技巧，让模型学习如何构建自己的思维链

    体在没有用户输入的情况下，自主重复执行推理和工具调用的过程，实现的参考代码如下：

```java
                       public String execute() {
                           List<String> results = new ArrayList<>();
                           while (currentStep < MAX_STEPS && !isFinished) {
                               currentStep++;
                               // 这里实现具体的步骤逻辑  
                               String stepResult = executeStep();
                               results.add("步骤 " + currentStep + ": " + stepResult);
                           }
                           if (currentStep >= MAX_STEPS) {
                               results.add("达到最大步骤数: " + MAX_STEPS);
                           }
                           return String.join("\n", results);
                       }
```

- ReAct模式：是结合了推理（Reasoning）和行动（Acting）的智能体架构，模仿人类解决问题时“推理-行动-观察”的循环，智能体常用的工作模式之一

  系统、知识库、工具调用（如搜索引擎，API接口等外部服务，MCP也算工具调用的一种），补充一种特殊常用的工具调用叫Compute Use，允许智能体和计算机环境交互，比如执行代码、操作文件系统等，像Claude等可以自己修改我们代码。

  - 使用智能体：1、平台中使用  2、软件中使用  3、程序中使用

    来实现高级的自主规划智能体吧！，可以通过阅读Open Manus的源码查看Agent的架构。

    - **AI智能体核心实现：学习Agent分层代理架构：**

      1、BaseAgent，是所有代理的基础，定义了代理状态管理和执行循环的核心逻辑

      ​	2、ReActAgent，实现了ReAct模式，将代理的执行过程分成思考和行动两个步骤

      ​	3、ToolCallAgent，在ReAct模式的基础上增加了工具调用的能力，就是工具调用机制的实现

      ​	4、Manus，是OpenManus的核心智能体实例，集成了各种工具和能力

​                               **关键实现细节**：1、工具系统设计  2、MCP协议支持

​                               			**工具系统设计：**

​                               					1、工具抽象层BaseTool，所有工具都是继承自BaseTool抽象基类，提供统一的接口和行为

​                               					2、终止工具Terminate：允许智能体通过AI大模型决定何时结束任务，避免无限循环和过早结束

​                               					3、询问工具AskHuman：允许智能体遇到无法解决问题向人类求助，给用户一个输入框让我们

​                               										  能更好地干预智能体完成任务的进程，提升了智能体的实用性和安全性

​                               					4、工具集合ToolCollection：管理多个工具实例，使OpenManus能灵活管理、添加、移除工具

​                               			**MCP协议支持：**

​                               					1、MCP与工具系统的集成

​                               					2、动态工具代理

​                               					3、Manus中的MCP集成机制

#### **自主实现Manus智能体：**

- 在dogaiagent下新建一个agent包，再在agent包下新建一个model包，再在model包下新建一个AgentState枚举类Enum，列举状态代码如下：

  ```java
  /**
   * 代理执行状态的枚举类
   */
  public enum AgentState {

      /**
       * 空闲状态
       */
      IDLE,

      /**
       * 运行中状态
       */
      RUNNING,

      /**
       * 已完成状态
       */
      FINISHED,

      /**
       * 错误状态
       */
      ERROR
  }
  ```

  - 然后在agent包下新建BaseAgent类、ReActAgent类、ToolCallAgent类、DogManus类

    ​

  ```java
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

      /**
       * 执行代理
       * @param userPrompt 用户输入
       * @return
       */
      public String run(String userPrompt){
          //基础校验
          if(this.state != AgentState.IDLE){
              throw new RuntimeException("Cannot run agent from state"+ this.state);
          }
          if(StrUtil.isBlank(userPrompt)){
              throw new RuntimeException("Cannot run agent with empty user prompt");
          }
          //执行更改状态
          this.state = AgentState.RUNNING;
          //记录消息上下文
          messageList.add(new UserMessage(userPrompt));
          //保存结果列表
          List<String> results = new ArrayList<>();
          try {
              //执行循环
              for (int i = 0; i < maxSteps && state !=AgentState.FINISHED; i++){
                  int stepNumber = i + 1;
                  currentStep = stepNumber;
                  log.info("Executing step {}/{}", stepNumber,maxSteps);
                  //单步执行
                  String stepResult = step();
                  String result = "Step " + stepNumber + ": " + stepResult;
                  results.add(result);
              }
              //检查是否超出步骤限制
              if(currentStep >= maxSteps){
                  state = AgentState.FINISHED;
                  results.add("Terminated:Reached max steps("+ maxSteps+")");
              }
              return String.join("\n",results);
          }catch (Exception e){
              state = AgentState.ERROR;
              log.error("error executing agent",e);
              return "执行错误"+e.getMessage();
          }finally {
              //清理资源
              this.cleanup();
          }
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
  ```

  - 在ReActAgent类里编写以下代码：

  ```java
  /**
   * ReAct代理抽象类
   * 实现思考-行动的循环模式
   */
  @EqualsAndHashCode(callSuper = true)
  @Data
  @Slf4j
  public abstract class ReActAgent extends BaseAgent {

      public abstract boolean think();

      public abstract String act();

      @Override
      public String step() {
          try{
          //思考
          boolean shouldAct = think();
          if(!shouldAct){
              return "思考完成-无需行动";
          }
          //行动
          return act();
          }catch (Exception e){
              //记录异常日志
              e.printStackTrace();
              return "执行错误"+e.getMessage();
          }
      }
  }
  ```

  **实现ToolCallAgent的两种方法：**

  - ToolCallAgent继承了ReActAgent，具体实现think()和act()，然后Spring AI的ChatClient已经支持工具调用，内部自动完成了think、act、observe，那我们该如何控制工具调用的执行呢？可以手动控制工具执行Spring AI 的这行代码控制了内部自动完成.internalToolExecutionEnabled(false)，我们只需关掉就可以自己手动控制了。然后呢注意一个点，咱们使用的是阿里的DashScopeChatModel大模型，不能使用.internalToolExecutionEnabled(false)这个来关掉，而是等会要用把withProxyToolCalls选项设为true，来禁止托管工具调用

    托管的工具调用能力，我们可以把所有的工具调用代码作为think方法，而act不定义任何动作。

    - 在ToolCallAgent类里编写以下代码：

  ```java
  /**
   * 处理工具调用代理抽象类，实现think和act方法，可以用作创建Manus实例的父类
   */
  @EqualsAndHashCode(callSuper = true)
  @Data
  @Slf4j
  public class ToolCallAgent extends ReActAgent {
      //定义可用的工具列表，Spring AI的工具对象是ToolCallback
      private final ToolCallback[] availableTools;

      //保存工具调用信息的响应
      private ChatResponse toolCallChatResponse;

      //工具调用管理者
      private final ToolCallingManager toolCallingManager;

      //禁用内置的工具调用机制，自己维护上下文
      private final ChatOptions chatOptions;

      public ToolCallAgent(ToolCallback[] availableTools) {
          super();
          this.availableTools = availableTools;
          this.toolCallingManager = ToolCallingManager.builder().build();
          // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
          this.chatOptions = DashScopeChatOptions.builder()
                  .withInternalToolExecutionEnabled(false)
                  .build();
      }

      @Override
      public boolean think() {
          //1、校验提示词，拼接用户提示词
          if (StrUtil.isNotBlank(getNextPrompt())) {
              UserMessage userMessage = new UserMessage(getNextPrompt());
              getMessageList().add(userMessage);
          }
          //2、调用AI大模型，获取工具调用结果
          List<Message> messageList = getMessageList();
          Prompt prompt = new Prompt(messageList, this.chatOptions);
          try{
              ChatResponse chatResponse = getChatClient().prompt(prompt)
                      .system(getSystemPrompt())
                      .tools(availableTools)
                      .call()
                      .chatResponse();
              //记录响应，用于等下的act步骤
              this.toolCallChatResponse = chatResponse;
              //3、解析工具调用结果，获取要调用的工具
              //助手消息
              AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
              //获取要调用的工具列表
              List<AssistantMessage.ToolCall> toolCallList = assistantMessage.getToolCalls();
              //输出提示信息
              String result = assistantMessage.getText();
              log.info(getName() + "的思考:" + result);
              log.info(getName() + "选择了:" + toolCallList.size() + "个工具来使用");
              String toolCallInfo = toolCallList.stream()
                      .map(toolCall -> String.format("工具名称：%s, 参数：%s",
                              toolCall.name(),
                              toolCall.arguments())
                      )
                      .collect(Collectors.joining("\n"));
              log.info(toolCallInfo);
              if (toolCallList.isEmpty()) {
                  //只有不调用工具时，才记录助手消息
                  getMessageList().add(assistantMessage);
                  return false;
              } else {
                  //需要调用工具时，无需记录助手消息，因为调用工具时会自动记录
                  return true;
              }
          } catch (Exception e){
              log.error(getName() + "的思考过程遇到了问题：" + e.getMessage());
              getMessageList().add(
                      new AssistantMessage("处理时遇到错误：" + e.getMessage()));
              return false;
          }
      }

      /**
       * 执行工具调用并处理结果
       *
       * @return 执行结果
       */
      @Override
      public String act() {
          if (!toolCallChatResponse.hasToolCalls()) {
              return "没有工具调用";
          }
          // 调用工具
          Prompt prompt = new Prompt(getMessageList(), chatOptions);
          ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
          // 记录消息上下文，conversationHistory 已经包含了助手消息和工具调用返回的结果
          setMessageList(toolExecutionResult.conversationHistory());
          // 当前工具调用的结果
          ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
          String results = toolResponseMessage.getResponses().stream()
                  .map(response -> "工具 " + response.name() + " 完成了它的任务！结果: " + response.responseData())
                  .collect(Collectors.joining("\n"));
          log.info(results);
          return results;
      }
  }
  ```

  - 然后我们还需要有一个终止的工具，让智能体能够自行决定任务结束，在tools包下新建一个TerminateTool类，编写以下代码：

  ```java
  public class TerminateTool {

      @Tool(description = """  
              Terminate the interaction when the request is met OR if the assistant cannot proceed further with the task.  
              "When you have finished all the tasks, call this tool to end the work.  
              """)
      public String doTerminate() {
          return "任务结束";
      }
  }
  ```

  - 然后在集中的工具注册ToolRegistration类里加上这个终止工具，最终代码如下：

  ```java
  /**
   * 集中的工具注册
   */
  @Configuration
  public class ToolRegistration {
      @Value("${search-api.api-key}")
      private String searchApiKey;

      @Bean
      public ToolCallback[] allTools() {
          FileOperationTool fileOperationTool = new FileOperationTool();
          WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
          WebScrapingTool webScrapingTool = new WebScrapingTool();
          ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
          TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
          PDFGenerationTool pdfGenerationTool = new PDFGenerationTool();
          TerminateTool terminateTool = new TerminateTool();
          return ToolCallbacks.from(
                  fileOperationTool,
                  webSearchTool,
                  webScrapingTool,
                  resourceDownloadTool,
                  terminalOperationTool,
                  pdfGenerationTool,
                  terminateTool
          );
      }
  }
  ```

  - 接着我们需要完善我们的act方法，判断是否调用了终止工具当调用了终止工具，修改状态为“已结束”，代码如下：

  ```java
      @Override
      public String act() {
          if (!toolCallChatResponse.hasToolCalls()) {
              return "没有工具调用";
          }
          // 调用工具
          Prompt prompt = new Prompt(getMessageList(), chatOptions);
          ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
          // 记录消息上下文，conversationHistory 已经包含了助手消息和工具调用返回的结果
          setMessageList(toolExecutionResult.conversationHistory());
          // 当前工具调用的结果
          ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
          String results = toolResponseMessage.getResponses().stream()
                  .map(response -> "工具 " + response.name() + " 完成了它的任务！结果: " + response.responseData())
                  .collect(Collectors.joining("\n"));
          //判断是否调用了终止工具
          boolean terminateToolCalled = toolResponseMessage.getResponses().stream()
                  .anyMatch(response -> "doTerminate".equals(response.name()));
          if(terminateToolCalled){
              setState(AgentState.FINISHED);
          }
          log.info(results);
          return results;
      }
  }

  ```

  - 然后咱们来编写DogManus类，代码如下：

  ```java
  @Component
  public class DogManus extends ToolCallAgent {

      public DogManus(ToolCallback[] allTools, ChatModel dashscopeChatModel) {
          super(allTools);
          this.setName("dogManus");
          String SYSTEM_PROMPT = """  
                  You are DogManus, an all-capable AI assistant, aimed at solving any task presented by the user.  
                  You have various tools at your disposal that you can call upon to efficiently complete complex requests.  
                  """;
          this.setSystemPrompt(SYSTEM_PROMPT);
          String NEXT_STEP_PROMPT = """  
                  Based on user needs, proactively select the most appropriate tool or combination of tools.  
                  For complex tasks, you can break down the problem and use different tools step by step to solve it.  
                  After using each tool, clearly explain the execution results and suggest the next steps.  
                  If you want to stop the interaction at any point, use the `terminate` tool/function call.  
                  """;
          this.setNextPrompt(NEXT_STEP_PROMPT);
          this.setMaxSteps(20);
          // 初始化客户端
          ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                  .defaultAdvisors(new MyLoggerAdvisor())
                  .build();
          this.setChatClient(chatClient);
      }
  }
  ```

  - 生成对应单元测试，测试一下，代码如下：

  ```java
  class DogManusTest {
      @Resource
      private DogManus yuManus;

      @Test
      void run() {
          String userPrompt = """  
                  我和家人要在国庆去福建福州旅行，给我推荐一个美丽景点，
                  并结合一些网络图片，制定一份详细的旅游计划，
                  并以 PDF 格式输出""";
          String answer = yuManus.run(userPrompt);
          Assertions.assertNotNull(answer);
      }
  }
  ```

  - 咱们思考一个问题？如果设定的步骤数很大，然后智能体在步骤限制内又一直无法解决用户的问题，就会一直重复回答反复执行，这时岂不是陷入了无限循环问题？所以我们可以添加一个循环检测和处理机制，来防止陷入无限循环，代码如下：

  ```java
  //定义出现重复助手信息的阈值
      private int duplicateThreshold = 2;
  //解决陷入无限循环问题
  // 每一步 step 执行完都要检查是否陷入循环
     if (isStuck()) {
   	 	handleStuckState();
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
  ```

  - 然后咱们前面提到一个叫AskHuman的功能，就是当AI没法回答时向用户寻求帮助，提示让用户进一步输入提示给AI，这边可以扩展补充一下，代码如下：

  ```java
  @Component
  public class AskHumanTool {

      private BaseAgent agent;

      public AskHumanTool(BaseAgent agent) {
          this.agent = agent;
      }

      /**
       * 思考是否需要向用户提问
       * @return 是否需要继续执行
       */
      public boolean think() {
          // 获取消息列表
          if (agent.getMessageList().isEmpty()) {
              return false;
          }

          // 获取最新的助手消息
          Message lastMessage = agent.getMessageList().get(agent.getMessageList().size() - 1);
          if (lastMessage instanceof AssistantMessage) {
              String content = lastMessage.getText();

              // 检查是否包含向用户询问的标记
              if (content != null && content.contains("[ASK_USER]")) {
                  // 提取问题
                  String question = content.substring(content.indexOf("[ASK_USER]") + 10);

                  // 向用户输出问题
                  System.out.println("智能体需要你的帮助: " + question);

                  // 获取用户输入
                  Scanner scanner = new Scanner(System.in);
                  String userAnswer = scanner.nextLine();

                  // 添加用户回答到消息列表
                  UserMessage userResponse = new UserMessage("用户回答: " + userAnswer);
                  agent.getMessageList().add(userResponse);

                  // 需要继续思考
                  return true;
              }
          }

          return false;
      }
  }
  ```

  - **智能体工作流（Workflow）**：单个智能体无法满足需求时，通过编排允许多个智能体协同工作，将复杂的任务分解为连贯的节点链，每个节点由最适合的智能体处理

    ing AI Alibaba Graph，相比于传统的工作流它们添加了AI的东西

    - OWL框架：本质就是让AI智能体来增强传统办公的场景，给AI工具调用让AI来数据分析、让AI来检索网页

      如何交流协作的协议
#### **十二、**

#### **AI服务化：**

- **AI应用接口开发**：平时开发的接口大多是同步的，就是等后端处理完再返回，那对于我们目前这个，导致AI响应速度比较慢，那用户要等很久肯定是不行的，所以目前大多都采用SSE技术实现流式输出，提升用户体验

  E流式输出，首先在TravelApp类里添加流式调用方法，代码如下：

```java
                       public Flux<String> doChatByStream(String message , String chatId){
                           return chatClient
                                   .prompt()
                                   .user(message)
                                   .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                           .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                                   .stream()
                                   .content();
                       }

```

- 然后我们来编写接口，在controller包下新建一个AiController类，实现接口代码如下：

  ```java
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
      @GetMapping("/travel_app/chat/sync")
      public String doChatWithTravelAppSync(String message , String chatId){
          return travelApp.doChat(message,chatId);
      }
      
      //使用SSEEmiter创建异步接口，通过send方法持续向SseEmitter发送消息（类似IO操作）
      @GetMapping("/travel_app/chat/sse/emitter")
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

  ```

  - 然后可以用Swagger接口文档来测试，或者使用CURL工具来测试（一般来说电脑自带了这个工具），可以打开终端输入以下命令：curl 'http://localhost:8123/api/ai/love_app/chat/sse?message=hello&chatId=1'或者可以在浏览器的F12里面选中网络请求来复杂CURL命令，很方便测试

    ​

    - 首先在BaseAgent类里面添加流式输出方法，代码如下：

  ```java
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

  ```

​                                       
​                                       

- 接着我们在AiController里编写智能体的接口，代码如下：

  ```java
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
  ```

​       然后跟前面一样的方法测试接口

- 那要使前端能调用后端，我们需要在后端配置跨域支持。在dogaiagent包下新建一个config包，再在config包下新建一个CorsConfig类，全局跨域配置代码如下：

  ​

  ```java
  /**
   * 全局跨域配置
   */
  @Configuration
  public class CorsConfig implements WebMvcConfigurer {

      @Override
      public void addCorsMappings(CorsRegistry registry) {
          // 覆盖所有请求
          registry.addMapping("/**")
                  // 允许发送 Cookie
                  .allowCredentials(true)
                  // 放行哪些域名（必须用 patterns，否则 * 会和 allowCredentials 冲突）
                  .allowedOriginPatterns("*")
                  .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                  .allowedHeaders("*")
                  .exposedHeaders("*");
      }
  }          
  ```


- **AI生成前端项目**：咱们使用Cursor生成前端代码
  - 首先在dog-ai-agent下新建一个目录dog-ai-agent-fronted，这样就可以整体提交到GitHub上，然后我们用Cursor打开这个dog-ai-agent-fronted文件夹，然后将准备的以下提示词粘贴给Cursor帮我们生成代码：

```markdown

          你是一位专业的前端开发，请帮我根据下列信息来生成对应的前端项目代码，使用Windows支持的命令来完成任务。

                           ## 需求

                           1）主页：用于切换不同的应用，风格要适合旅游网站的风格，要能够吸引到想要旅游的人的风格

                           2）页面 1：旅游规划助手。页面风格为聊天室，上方是聊天记录（用户信息在右边，AI 信息在左边），下方是输入框，进入页面后自动生成一个聊天室 id，用于区分不同的会话。通过 SSE 的方式调用 doChatWithTravelAppSse 接口，实时显示对话内容。

                           3）页面 2：AI 超级智能体应用。页面风格同页面 1，但是调用 doChatWithManus 接口，也是实时显示对话内容。

                           ## 技术选型

                           1. Vue3 项目
                           2. Axios 请求库

                           ## 后端接口信息

                           接口地址前缀：http://localhost:8123/api

                           ## SpringBoot 后端接口代码
                           @RestController
                           @RequestMapping("/ai")
                           public class AiController {
                           @GetMapping(value = "/travel_app/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
                           public Flux<String> doChatWithTravelAppSse(String message, String chatId) {
                               return travelApp.doChatByStream(message, chatId);
                           }

                           @GetMapping("/manus/chat")
                           public SseEmitter doChatWithManus(String message) {
                               DogManus dogManus = new DogManus(allTools, dashscopeChatModel);
                               return dogManus.runStream(message);
                           	}
                          }
```

生成后我们可以按需求让Cursor修改前端。



- AI服务Serverless部署前后端
