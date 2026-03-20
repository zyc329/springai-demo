package com.zyc.ai.base02_tools.tools;

import cn.hutool.core.io.file.FileReader;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class ReadFile2 {
    @Tool(name = "readFile", description = "这是一个可以根据路径提取文件内容的工具")
    public String readFile(
            @ToolParam (description = "文件的绝对路径",required = true) String filePath,
            @ToolParam (description = "文件编码默认编码utf-8",required = false) String encoding) {
        FileReader fileReader = new FileReader(filePath,encoding!=null?encoding:"utf-8");
        return fileReader.readString();
    }
}
