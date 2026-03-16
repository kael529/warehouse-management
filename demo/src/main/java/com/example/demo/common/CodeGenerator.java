package com.example.demo.common;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Collections;

public class CodeGenerator {
    public static void main(String[] args) {
        // 1. 数据库配置（改成你的！）
        String url = "jdbc:mysql://localhost:3306/warehouse?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "root";  // ← 改成你的MySQL密码

        // 2. 包名配置（改成你的！）
        String parentPackage = "com.example.demo";  // 你的父包名
        String moduleName = "";  // 模块名，没有就留空

        // 3. 输出路径（一般不用改）
        String projectPath = System.getProperty("user.dir") + "/demo";  // 当前项目路径
        String outputDir = projectPath + "/src/main/java";
        String mapperXmlDir = projectPath + "/src/main/resources/mapper";

        // 4. 开始生成
        FastAutoGenerator.create(url, username, password)
                // 全局配置
                .globalConfig(builder -> {
                    builder.author("lys")  // ← 改成你的名字
                            .outputDir(outputDir)
                            .disableOpenDir()  // 生成后不自动打开文件夹
                            .enableSwagger()  // 开启Swagger注解（如果用了就开）
                            .commentDate("yyyy-MM-dd");
                })
                // 包配置
                .packageConfig(builder -> {
                    builder.parent(parentPackage)
                            .moduleName(moduleName)
                            .entity("entity")
                            .service("service")
                            .serviceImpl("service.impl")
                            .mapper("mapper")
                            .xml("mapper.xml")
                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml, mapperXmlDir));
                })
                // 策略配置
                .strategyConfig(builder -> {
                    builder.addInclude("record")  // ← 要生成的表名，可以写多个，比如 "user", "role"
                            .addTablePrefix("")  // 表前缀过滤，比如 "t_" 开头的表，生成时会去掉前缀

                            // Entity策略
                            .entityBuilder()
                            .enableLombok()  // 启用Lombok
                            .enableChainModel()  // 链式模型
                            .enableTableFieldAnnotation()  // 字段注解
                            .naming(NamingStrategy.underline_to_camel)  // 下划线转驼峰
                            .columnNaming(NamingStrategy.underline_to_camel)

                            // Controller策略
                            .controllerBuilder()
                            .enableRestStyle()  // @RestController
                            .enableHyphenStyle()  // 路径使用连字符

                            // Mapper策略
                            .mapperBuilder()
                            .enableBaseResultMap()  // 生成通用的resultMap
                            .enableBaseColumnList()  // 生成通用的columnList
                            .formatMapperFileName("%sMapper")
                            .formatXmlFileName("%sMapper");
                })
                .templateEngine(new FreemarkerTemplateEngine())  // 使用Freemarker模板
                .execute();

        System.out.println("代码生成完成！");
    }
}