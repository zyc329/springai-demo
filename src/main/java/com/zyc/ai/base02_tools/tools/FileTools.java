package com.zyc.ai.base02_tools.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileReader;
import cn.hutool.core.io.file.FileWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
public class FileTools {
    @Tool(name = "readFile",description = "读取文件工具")
    public String readFile(
            @ToolParam(description = "读取文件的路径",required = true) String filePath,
            @ToolParam(description = "读取文件的编码",required = true) String encoding) {
        log.info("【readFile被调用】");
        FileReader fileReader = null;
        try {
             fileReader = new FileReader(filePath,encoding!=null?encoding:"utf-8");
             return "读取到的文件内容："+fileReader.readString();
        }catch (Exception e){
            log.error("【文件读取失败】",e);
            return "文件读取失败"+e;
        }
    }
    
    @Tool(name = "writeFile",description = "写入文件工具")
    public String writeFile(
            @ToolParam(description = "写入文件的路径",required = true) String filePath,
            @ToolParam(description = "写入文件的内容",required = true) String content) {
        log.info("【writeFile被调用】");
        log.info("【写入文件】:{}",filePath);
        log.info("【写入内容】:{}",content);
        try {
            FileWriter writer = new FileWriter(filePath);
            writer.write(content);
            return "文件写入成功:" + filePath;
        }catch (Exception e){
            log.error("【文件写入失败】",e);
            return "文件写入失败"+e;
        }
    }
    
    @Tool(name = "listDirectoryTool",description = "列出制定目录的所有文件夹和文件")
    public String listDirectoryTool(@ToolParam(description = "目录路径",required = true) String directoryPath) {
        log.info("【listDirectory被调用】");
        log.info("【列出目录】:{}",directoryPath);

        try {
            File[] files = FileUtil.ls(directoryPath);
            return "目录内容："+ Arrays.stream(files).map(File::getName).collect(Collectors.joining("\n"));
        }catch (Exception e){
            log.error("【创建目录失败】",e);
            return "创建目录失败"+e;
        }
    }
    
    @Tool(name = "executeCommand",description = "执行系统命令，支持指定工作目录，实时显示输出")
    public String executeCommandTool(
            @ToolParam(description = "要被执行的命令",required = true) String command,
            @ToolParam(description = "工作目录（推荐指定）",required = false) String workingDirectory) {
        log.info("【executeCommand 被调用】");
        log.info("【执行命令】:{}",command);
        log.info("【工作目录】:{}",workingDirectory);
            
        try {
            String cwd = workingDirectory != null ? workingDirectory : System.getProperty("user.dir");

            String os = System.getProperty("os.name").toLowerCase();
            String shell = os.contains("windows") ? "cmd.exe" : "/bin/bash";
            String flag = os.contains("windows") ? "/c" : "-c";
            ProcessBuilder pb = new ProcessBuilder(shell, flag, command);

            pb.directory(new File(cwd));
            pb.redirectErrorStream(true);
            Process process = pb.start();
                
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.info("[命令输出]: {}", line);
                    output.append(line).append("\n");
                }
            }
                
            int exitCode = process.waitFor();
                
            if (exitCode == 0) {
                String cwdInfo = workingDirectory != null 
                    ? "\n\n重要提示：命令在目录 \"" + workingDirectory + "\" 中执行成功。如果需要在这个项目目录中继续执行命令，请使用 workingDirectory: \"" + workingDirectory + "\" 参数，不要使用 cd 命令。"
                    : "";
                return "命令执行成功：" + command + cwdInfo;
            } else {
                return "命令执行失败，退出码：" + exitCode;
            }
        } catch (Exception e) {
            log.error("【执行命令失败】",e);
            return "命令执行失败：" + e.getMessage();
        }
    }
}
