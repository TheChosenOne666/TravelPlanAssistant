package com.xiaolou.dogaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class WebScrapingToolTest {

    @Test
    void scrapeWebPage() {
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String url = "https://www.baidu.com/";
        String result = webScrapingTool.scrapeWebPage(url);
        Assertions.assertNotNull(result);
    }
}