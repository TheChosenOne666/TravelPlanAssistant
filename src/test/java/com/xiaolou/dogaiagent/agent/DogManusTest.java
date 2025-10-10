package com.xiaolou.dogaiagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
