package org.sdau.aicodehelper.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class FileSystemTools {
    @Tool("列出目录下的所有文件")
    public String listDirectory(
            @P("目录路径") String path,
            @P("是否递归") Boolean recursive) throws IOException {

        Path dirPath = Path.of(path);

        StringBuilder sb = new StringBuilder();

        if(Boolean.TRUE.equals(recursive)){
            //递归遍历目录下的所有文件(包括子目录)
            Files.walk(dirPath)
                    .filter(Files::isRegularFile) //只保留普通文件
                    .forEach(p->sb.append(p.toString()).append("\n"));
        }else{
            Files.list(dirPath)
                    .forEach(p->sb.append(p.toString()).append("\n"));
        }

        return sb.toString();

    }
}
