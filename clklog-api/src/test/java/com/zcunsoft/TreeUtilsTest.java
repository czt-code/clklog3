// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

package com.zcunsoft;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zcunsoft.clklog.api.models.visituri.UriPathNode;
import com.zcunsoft.clklog.api.utils.TreeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;


/**
 * Unit test for tree utils.
 */
public class TreeUtilsTest {
    @TestFactory
    Collection<DynamicTest> dynamicTestsMiniProgramTreeUtils() throws IOException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        TypeReference<List<UriPathNode>> uriPathNodeListTypeReference = new TypeReference<List<UriPathNode>>() {
        };

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        File file = new File("src/test/resources/mini_program_build_tree.txt");
        List<String> lineList = Files.readAllLines(file.toPath());

        for (int i = 0; i < lineList.size(); i++) {
            String line = lineList.get(i);
            if (StringUtils.isNotBlank(line)) {
                List<String> uriPathList = new ArrayList<>(Arrays.asList(line.split(",", -1)));

                List<UriPathNode> actual = TreeUtils.buildTree(uriPathList, "");
                UriPathNode[] actualArray = actual.toArray(new UriPathNode[0]);

                String expectedContent = FileUtils.readFileToString(new File("src/test/resources/mini_program_build_tree_" + (i + 1) + ".txt"), "utf-8");

                List<UriPathNode> expected = objectMapper.readValue(expectedContent, uriPathNodeListTypeReference);
                UriPathNode[] expectedArray = expected.toArray(new UriPathNode[0]);
                dynamicTestList.add(dynamicTest("test MiniProgram build Tree", () -> Assertions.assertArrayEquals(expectedArray, actualArray, "ok")));
            }
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestsNativeTreeUtils() throws IOException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        TypeReference<List<UriPathNode>> uriPathNodeListTypeReference = new TypeReference<List<UriPathNode>>() {
        };

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        File file = new File("src/test/resources/native_build_tree.txt");
        List<String> lineList = Files.readAllLines(file.toPath());

        for (int i = 0; i < lineList.size(); i++) {
            String line = lineList.get(i);
            if (StringUtils.isNotBlank(line)) {
                List<String> uriPathList = new ArrayList<>(Arrays.asList(line.split(",", -1)));

                List<UriPathNode> actual = TreeUtils.buildTree(uriPathList, "");
                UriPathNode[] actualArray = actual.toArray(new UriPathNode[0]);

                System.out.println(objectMapper.writeValueAsString(actual));
                String expectedContent = FileUtils.readFileToString(new File("src/test/resources/native_build_tree_" + (i + 1) + ".txt"), "utf-8");

                List<UriPathNode> expected = objectMapper.readValue(expectedContent, uriPathNodeListTypeReference);
                UriPathNode[] expectedArray = expected.toArray(new UriPathNode[0]);
                dynamicTestList.add(dynamicTest("test Native build Tree", () -> Assertions.assertArrayEquals(expectedArray, actualArray, "ok")));
            }
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestsSinglePageHashUrlPathTreeUtils() throws IOException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        TypeReference<List<UriPathNode>> uriPathNodeListTypeReference = new TypeReference<List<UriPathNode>>() {
        };

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        File file = new File("src/test/resources/single_page_hash_urlpath_build_tree.txt");
        List<String> lineList = Files.readAllLines(file.toPath());

        for (int i = 0; i < lineList.size(); i++) {
            String line = lineList.get(i);
            if (StringUtils.isNotBlank(line)) {
                List<String> uriPathList = new ArrayList<>(Arrays.asList(line.split(",", -1)));

                List<UriPathNode> actual = TreeUtils.buildTree(uriPathList, "");
                UriPathNode[] actualArray = actual.toArray(new UriPathNode[0]);

                System.out.println(objectMapper.writeValueAsString(actual));
                String expectedContent = FileUtils.readFileToString(new File("src/test/resources/single_page_hash_urlpath_build_tree_" + (i + 1) + ".txt"), "utf-8");

                List<UriPathNode> expected = objectMapper.readValue(expectedContent, uriPathNodeListTypeReference);
                UriPathNode[] expectedArray = expected.toArray(new UriPathNode[0]);
                dynamicTestList.add(dynamicTest("test single page hash urlpath build Tree", () -> Assertions.assertArrayEquals(expectedArray, actualArray, "ok")));
            }
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestsSinglePageHistoryUrlPathTreeUtils() throws IOException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        TypeReference<List<UriPathNode>> uriPathNodeListTypeReference = new TypeReference<List<UriPathNode>>() {
        };

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        File file = new File("src/test/resources/single_page_history_urlpath_build_tree.txt");
        List<String> lineList = Files.readAllLines(file.toPath());

        for (int i = 0; i < lineList.size(); i++) {
            String line = lineList.get(i);
            if (StringUtils.isNotBlank(line)) {
                List<String> uriPathList = new ArrayList<>(Arrays.asList(line.split(",", -1)));

                List<UriPathNode> actual = TreeUtils.buildTree(uriPathList, "");
                UriPathNode[] actualArray = actual.toArray(new UriPathNode[0]);

                System.out.println(objectMapper.writeValueAsString(actual));
                String expectedContent = FileUtils.readFileToString(new File("src/test/resources/single_page_history_urlpath_build_tree_" + (i + 1) + ".txt"), "utf-8");

                List<UriPathNode> expected = objectMapper.readValue(expectedContent, uriPathNodeListTypeReference);
                UriPathNode[] expectedArray = expected.toArray(new UriPathNode[0]);
                dynamicTestList.add(dynamicTest("test single page history urlpath build Tree", () -> Assertions.assertArrayEquals(expectedArray, actualArray, "ok")));
            }
        }
        return dynamicTestList;
    }
}
