#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
简化版：将 Testing_Complete.md 转换为 Apifox 导入格式
"""

import json
import re
from pathlib import Path

def extract_test_cases(md_file):
    """从 Markdown 提取测试用例"""

    with open(md_file, 'r', encoding='utf-8') as f:
        content = f.read()

    test_cases = []

    # 分割所有测试用例（支持 #### 1. 和 #### 1.1. 格式）
    pattern = r'\n####\s*(\d+(?:\.\d+)?)\.?\s+([^\n]+)'
    matches = list(re.finditer(pattern, content))

    print(f"[*] 找到 {len(matches)} 个测试用例标题")

    for i, match in enumerate(matches):
        case_num = match.group(1)
        case_name = match.group(2).strip()

        # 提取当前用例的内容（到下一个用例或文件末尾）
        start = match.end()
        end = matches[i+1].start() if i+1 < len(matches) else len(content)
        case_content = content[start:end]

        # 提取 curl 命令
        curl_match = re.search(r'```bash\n([\s\S]*?)```', case_content)
        if not curl_match:
            continue

        curl_cmd = curl_match.group(1).strip()

        # 解析 curl 命令
        method = "GET"
        url = ""
        headers = {}
        body = None

        # 提取方法
        method_match = re.search(r'-X\s+(\w+)', curl_cmd)
        if method_match:
            method = method_match.group(1).upper()

        # 提取 URL
        url_match = re.search(r'(https?://[^\s\\\']+)', curl_cmd)
        if url_match:
            url = url_match.group(1).strip()
            url = re.sub(r'[\\\']+$', '', url)
        else:
            # 尝试匹配 /api/xxx 格式
            url_match = re.search(r'(/api/[^\s\\\']+)', curl_cmd)
            if url_match:
                url = url_match.group(1).strip()

        # 提取 Headers
        for header_match in re.finditer(r'-H\s+[\'"]([^\'"]+)[\'"]', curl_cmd):
            header = header_match.group(1)
            if ':' in header:
                key, value = header.split(':', 1)
                headers[key.strip()] = value.strip()

        # 提取 Body
        body_match = re.search(r"-d\s+['\"](.+?)['\"]", curl_cmd, re.DOTALL)
        if body_match:
            try:
                body = json.loads(body_match.group(1).strip())
            except:
                body = {"raw": body_match.group(1).strip()}

        # 提取预期响应
        expected_match = re.search(r'\*\*预期：\*\*\s*([^\n]+)', case_content)
        expected = expected_match.group(1).strip() if expected_match else ""

        # 提取响应示例
        response_example = None
        response_match = re.search(r'\*\*响应示例：\*\*\s*```json\n([\s\S]*?)```', case_content)
        if response_match:
            try:
                response_example = json.loads(response_match.group(1))
            except:
                response_example = response_match.group(1).strip()

        test_case = {
            "name": f"[{case_num}] {case_name}",
            "request": {
                "method": method,
                "url": url,
                "headers": headers,
            },
            "expected": expected,
            "response_example": response_example
        }

        if body:
            test_case["request"]["body"] = {
                "mode": "json",
                "json": body
            }

        test_cases.append(test_case)

    return test_cases


def generate_apifox_json(test_cases, output_file):
    """生成 Apifox 导入格式"""

    apifox_data = {
        "openapi": "3.0.0",
        "info": {
            "title": "观澜博物馆 API 测试集合（完整版）",
            "description": "基于 Testing.md 和 TESTING_SUPPLEMENT.md 自动生成",
            "version": "2.0.0"
        },
        "servers": [
            {
                "url": "http://localhost:8080",
                "description": "本地开发环境"
            }
        ],
        "paths": {},
        "components": {
            "securitySchemes": {
                "BearerAuth": {
                    "type": "http",
                    "scheme": "bearer",
                    "bearerFormat": "JWT",
                    "description": "JWT Token"
                }
            }
        }
    }

    # 按 URL 分组
    url_groups = {}
    for case in test_cases:
        url = case["request"]["url"]
        if '?' in url:
            path = url.split('?')[0]
        else:
            path = url

        # 提取路径部分
        if '://' in path:
            parts = path.split('/')
            path = '/' + '/'.join(parts[3:])

        if not path:
            continue

        if path not in url_groups:
            url_groups[path] = []

        url_groups[path].append(case)

    # 生成 paths
    for path, cases in url_groups.items():
        apifox_data["paths"][path] = {}

        for case in cases:
            method = case["request"]["method"].lower()

            operation = {
                "summary": case["name"],
                "description": case["expected"],
                "operationId": case["name"].replace(' ', '_').replace('[', '').replace(']', '')[:50],
                "responses": {}
            }

            # 安全要求
            if "Authorization" in case["request"]["headers"]:
                operation["security"] = [{"BearerAuth": []}]

            # Headers
            headers = {}
            for key, value in case["request"]["headers"].items():
                if key.lower() != "authorization":
                    headers[key] = {
                        "schema": {"type": "string", "default": value},
                        "example": value
                    }

            if headers:
                operation["parameters"] = [
                    {
                        "name": key,
                        "in": "header",
                        "required": True,
                        "schema": {"type": "string", "example": value}
                    }
                    for key, value in headers.items()
                ]

            # Request Body
            if "body" in case["request"]:
                operation["requestBody"] = {
                    "content": {
                        "application/json": {
                            "schema": {"type": "object", "example": case["request"]["body"]["json"]},
                            "example": case["request"]["body"]["json"]
                        }
                    }
                }

            # Response
            if case.get("response_example"):
                status = "200"
                if isinstance(case["response_example"], dict):
                    if "code" in case["response_example"]:
                        status = str(case["response_example"]["code"])

                operation["responses"][status] = {
                    "description": case["expected"],
                    "content": {
                        "application/json": {
                            "example": case["response_example"]
                        }
                    }
                }
            else:
                operation["responses"]["200"] = {"description": case["expected"]}

            apifox_data["paths"][path][method] = operation

    # 保存
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(apifox_data, f, ensure_ascii=False, indent=2)

    print(f"[+] 生成完成：{output_file}")
    print(f"   - 测试用例：{len(test_cases)}")
    print(f"   - API 路径：{len(url_groups)}")


if __name__ == "__main__":
    md_file = Path(__file__).parent.parent / "docs" / "Testing_Complete.md"
    output_file = Path(__file__).parent.parent / "docs" / "apifox_import_complete.json"

    print(f"[*] 读取：{md_file}")
    test_cases = extract_test_cases(md_file)
    print(f"[*] 提取：{len(test_cases)} 个测试用例")

    generate_apifox_json(test_cases, output_file)
