package com.zyc.ai.base02_tools.tools;

import cn.hutool.core.io.file.FileReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;

@Slf4j
public class ReadFile1 {
    public String readFile(
            @ToolParam (description = "文件的绝对路径",required = true) String filePath,
            @ToolParam (description = "文件编码默认编码utf-8",required = false) String encoding) {
        log.info("【readFile被调用】");
        // 读取文件
        FileReader fileReader = new FileReader(filePath,encoding!=null?encoding:"utf-8");
        log.info("【文件读取完毕】:{}", fileReader.readString());
        return fileReader.readString();
    }
}
