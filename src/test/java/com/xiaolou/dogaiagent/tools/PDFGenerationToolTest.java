package com.xiaolou.dogaiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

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
