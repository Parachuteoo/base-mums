#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
将 Testing.md 转换为 Apifox 导入格式
"""

import json
import re
from pathlib import Path

def parse_testing_md(md_file):
    """解析 Testing.md 文件，提取测试用例"""

    with open(md_file, 'r', encoding='utf-8') as f:
        content = f.read()

    # 存储所有测试用例
    test_cases = []

    # 按 #### 分割（支持 1. 和 1.1. 两种格式）
    # 匹配 #### 1. 或 #### 1.1. 开头的行
    cases = re.split(r'\n####\s*\d+(?:\.\d+)?\.?\s+', content)

    for case in cases[1:]:  # 跳过第一个（标题部分）
        # 提取用例名称
        case_name_match = re.match(r'([^\n]+)', case)
        if not case_name_match:
            continue

        case_name = case_name_match.group(1).strip()
        case_name = re.sub(r'^####?\s*\d*\.?\s*', '', case_name)  # 清理编号

            # 提取 curl 命令
            curl_match = re.search(r'```bash\n([\s\S]*?)```', case)
            if not curl_match:
                continue

            curl_cmd = curl_match.group(1).strip()

            # 提取方法、URL、Headers、Body
            method = "GET"
            url = ""
            headers = {}
            body = None

            # 提取请求方法
            method_match = re.search(r'-X\s+(\w+)', curl_cmd)
            if method_match:
                method = method_match.group(1).upper()

            # 提取 URL
            # curl 命令后的 URL 可能是：
            # curl -s -X POST http://...  （无引号）
            # curl -s "http://..."           （双引号）
            # curl -s 'http://...'           （单引号）
            # 先尝试匹配完整的 URL（包括 localhost 或 IP）
            url_match = re.search(r'curl\s+[^\n]*?(https?://[^\s\\\\]+)', curl_cmd)
            if url_match:
                url = url_match.group(1).strip()
                # 移除可能的尾随字符
                url = re.sub(r'[\\\\]+$', '', url)
            else:
                # 尝试匹配相对路径
                url_match = re.search(r'curl\s+[^\n]*?(/api/[^\s\\\\]+)', curl_cmd)
                if url_match:
                    url = url_match.group(1).strip()
                    url = re.sub(r'[\\\\]+$', '', url)

            # 提取 Headers
            headers_matches = re.findall(r'-H\s+"([^"]+)"', curl_cmd)
            for header in headers_matches:
                if ':' in header:
                    key, value = header.split(':', 1)
                    headers[key.strip()] = value.strip()

            # 提取 Body (-d 参数)
            body_match = re.search(r"-d\s+['\"](.+?)['\"]", curl_cmd, re.DOTALL)
            if body_match:
                try:
                    body_str = body_match.group(1).strip()
                    # 尝试解析 JSON
                    body = json.loads(body_str)
                except json.JSONDecodeError:
                    body = {"raw": body_str}

            # 提取预期响应
            expected_match = re.search(r'\*\*预期：\*\*\s*([^\n]+)', case)
            expected = expected_match.group(1).strip() if expected_match else ""

            # 提取响应示例
            response_example = None
            response_match = re.search(r'\*\*响应示例：\*\*\s*```json\n([\s\S]*?)```', case)
            if response_match:
                try:
                    response_example = json.loads(response_match.group(1))
                except json.JSONDecodeError:
                    response_example = response_match.group(1).strip()

            test_case = {
                "name": f"[{module_name}] {case_name}",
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

    # Apifox 导入格式（基于 OpenAPI 3.0）
    apifox_data = {
        "openapi": "3.0.0",
        "info": {
            "title": "观澜博物馆 API 测试集合",
            "description": "基于 Testing.md 自动生成的测试用例",
            "version": "1.0.0"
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
                    "description": "JWT Token（从登录接口获取）"
                }
            }
        }
    }

    # 按 URL 分组
    url_groups = {}
    for case in test_cases:
        # 提取路径（去掉 query string）
        url = case["request"]["url"]
        if '?' in url:
            path = url.split('?')[0]
        else:
            path = url

        # 提取环境变量部分（如 localhost:8080）
        if '://' in path:
            path = '/' + '/'.join(path.split('/')[3:])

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
                "operationId": case["name"].replace(' ', '_').replace('[', '').replace(']', ''),
                "responses": {}
            }

            # 添加安全要求（如果有 Authorization header）
            if "Authorization" in case["request"]["headers"]:
                operation["security"] = [{"BearerAuth": []}]

            # 添加请求头
            headers = {}
            for key, value in case["request"]["headers"].items():
                if key.lower() != "authorization":  # Authorization 由 security 处理
                    headers[key] = {
                        "schema": {
                            "type": "string",
                            "default": value,
                            "example": value
                        }
                    }

            if headers:
                operation["parameters"] = [
                    {
                        "name": key,
                        "in": "header",
                        "required": True,
                        "schema": {
                            "type": "string",
                            "example": value
                        }
                    }
                    for key, value in headers.items()
                ]

            # 添加请求体
            if "body" in case["request"]:
                operation["requestBody"] = {
                    "content": {
                        "application/json": {
                            "schema": {
                                "type": "object",
                                "example": case["request"]["body"]["json"]
                            },
                            "example": case["request"]["body"]["json"]
                        }
                    }
                }

            # 添加响应示例
            if case.get("response_example"):
                status = "200"
                if isinstance(case["response_example"], dict):
                    if "code" in case["response_example"]:
                        status = str(case["response_example"]["code"])
                    else:
                        status = "200"

                operation["responses"][status] = {
                    "description": case["expected"],
                    "content": {
                        "application/json": {
                            "example": case["response_example"]
                        }
                    }
                }
            else:
                operation["responses"]["200"] = {
                    "description": case["expected"]
                }

            # 合并相同方法的操作（不覆盖，用数组）
            if method in apifox_data["paths"][path]:
                # 如果已有相同方法，添加为备选（实际不会发生）
                continue
            else:
                apifox_data["paths"][path][method] = operation

    # 保存文件
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(apifox_data, f, ensure_ascii=False, indent=2)

    print(f"[+] 生成 Apifox 导入文件：{output_file}")
    print(f"   - 测试用例数：{len(test_cases)}")
    print(f"   - API 路径数：{len(url_groups)}")


if __name__ == "__main__":
    # 使用合并后的完整测试文件
    md_file = Path(__file__).parent.parent / "docs" / "Testing_Complete.md"
    output_file = Path(__file__).parent.parent / "docs" / "apifox_import_complete.json"

    print(f"[*] 读取文件：{md_file}")
    test_cases = parse_testing_md(md_file)

    print(f"[*] 解析完成：{len(test_cases)} 个测试用例")

    generate_apifox_json(test_cases, output_file)

    print("\n[+] 完成！")
