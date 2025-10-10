伴旅AI
这是一个旅游规划领域的AI超级智能体项目
作者：小楼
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
