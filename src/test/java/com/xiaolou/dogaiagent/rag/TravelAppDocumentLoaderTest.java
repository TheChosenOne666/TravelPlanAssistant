package com.xiaolou.dogaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TravelAppDocumentLoaderTest {
    @Resource
    private TravelAppDocumentLoader travelAppDocumentLoader;

    @Test
    void loadMarkdowns() {
        travelAppDocumentLoader.loadMarkdowns();
    }
}