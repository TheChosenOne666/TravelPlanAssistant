//package com.xiaolou.dogaiagent.rag;
//
//import jakarta.annotation.Resource;
//import org.junit.jupiter.api.Test;
//import org.springframework.ai.document.Document;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.List;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//@SpringBootTest
//class PgVectorVectorStoreConfigTest {
//    @Resource
//    private VectorStore pgVectorVectorStore;
//    @Test
//    void pgVectorVectorStore() {
//        List<Document> documents = List.of(
//                new Document("我是小楼，很高兴认识你", Map.of("meta1", "meta1")),
//                new Document("旅游如何预订景点"),
//                new Document("有什么美食推荐", Map.of("meta2", "meta2")));
//
//        // 添加文件
//        pgVectorVectorStore.add(documents);
//
//        // 相似度查询
//        List<Document> results = this.pgVectorVectorStore.similaritySearch(SearchRequest.builder().query("我是谁，阿巴阿巴").topK(3).build());
//    }
//}
