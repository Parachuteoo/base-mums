#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
终极版：生成清晰分类的 Apifox 导入文件
- 12 个业务模块分类
- P0/P1/P2 优先级标签
- 修复路径问题
- 优化标签和描述
"""

import json
import re
from pathlib import Path
from collections import defaultdict

def extract_test_cases(md_file):
    """提取测试用例"""
    with open(md_file, 'r', encoding='utf-8') as f:
        content = f.read()

    test_cases = []
    pattern = r'\n####\s*(\d+(?:\.\d+)?)\.?\s+([^\n]+)'
    matches = list(re.finditer(pattern, content))

    print(f"[*] 找到 {len(matches)} 个测试用例")

    for i, match in enumerate(matches):
        case_num = match.group(1)
        case_name = match.group(2).strip()

        start = match.end()
        end = matches[i+1].start() if i+1 < len(matches) else len(content)
        case_content = content[start:end]

        # 提取 curl
        curl_match = re.search(r'```bash\n([\s\S]*?)```', case_content)
        if not curl_match:
            continue

        curl_cmd = curl_match.group(1).strip()

        # 解析 curl
        method = "GET"
        url = ""
        headers = {}
        body = None

        # 方法
        method_match = re.search(r'-X\s+(\w+)', curl_cmd)
        if method_match:
            method = method_match.group(1).upper()

        # URL - 增强匹配
        # 匹配 http://localhost:8080/api/xxx 或 /api/xxx
        url_patterns = [
            r'(https?://[^\s\\\']+)',  # 完整 URL
            r'([\'"]?(https?://[^\s\\\']+)[\'"]?)',  # 带引号的 URL
            r'([\'"]?(/api/[^\s\\\']+)[\'"]?)',  # 相对路径
            r'(/api/[^\s\\\'\?]+(?:\?[^\s\\\']*)?)',  # 带 query string
        ]

        for pattern in url_patterns:
            url_match = re.search(pattern, curl_cmd)
            if url_match:
                # 提取最长的匹配
                candidate = max(url_match.groups(), key=len) if url_match.lastindex > 1 else url_match.group(1)
                url = candidate.strip('"').strip("'").strip()
                if url:
                    break

        # Headers
        for header_match in re.finditer(r'-H\s+[\'"]([^\'"]+)[\'"]', curl_cmd):
            header = header_match.group(1)
            if ':' in header:
                key, value = header.split(':', 1)
                headers[key.strip()] = value.strip()

        # Body
        body_match = re.search(r"-d\s+['\"](.+?)['\"]", curl_cmd, re.DOTALL)
        if body_match:
            try:
                body = json.loads(body_match.group(1).strip())
            except:
                body = {"raw": body_match.group(1).strip()}

        # 预期响应
        expected_match = re.search(r'\*\*预期：\*\*\s*([^\n]+)', case_content)
        expected = expected_match.group(1).strip() if expected_match else ""

        # 响应示例
        response_example = None
        response_match = re.search(r'\*\*响应示例：\*\*\s*```json\n([\s\S]*?)```', case_content)
        if response_match:
            try:
                response_example = json.loads(response_match.group(1))
            except:
                response_example = response_match.group(1).strip()

        # 分类
        module = classify_module(url, case_name)
        priority = classify_priority(case_name, module)

        test_case = {
            "id": case_num,
            "name": case_name,
            "module": module,
            "priority": priority,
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


def classify_module(url, name):
    """业务模块分类"""

    # 清理 URL
    clean_url = url.replace('"', '').replace("'", '')

    # 模块定义（优先级从高到低）
    module_rules = [
        ('认证授权', ['/auth/login', '/auth/logout', '/auth/refresh', '/auth/wechat']),
        ('用户管理', ['/admin/users', '/admin/roles', '/admin/permissions']),
        ('展览管理', ['/exhibition']),
        ('时段票价', ['/timeslot', '/ticket-price']),
        ('预约管理', ['/reservation']),
        ('票务管理', ['/payment', '/ticket']),
        ('核销管理', ['/verify', '/qrcode']),
        ('会员管理', ['/member', '/coupon']),
        ('讲解员', ['/guide']),
        ('文件管理', ['/file']),
        ('通知推送', ['/notification']),
        ('数据报表', ['/report', '/dashboard']),
    ]

    # 按 URL 匹配
    for module, keywords in module_rules:
        for keyword in keywords:
            if keyword in clean_url:
                return module

    # 按名称匹配
    name_modules = {
        '认证授权': ['登录', '登出', 'Token', 'password'],
        '用户管理': ['用户', '角色', '权限'],
        '展览管理': ['展览', 'exhibition'],
        '票务管理': ['订单', '支付', '退款', 'ticket', 'order'],
        '核销管理': ['核销', 'QR', '二维码', 'verify'],
        '会员管理': ['会员', '积分', 'coupon', 'member'],
        '讲解员': ['讲解员', '导游', 'guide', 'guide-schedule'],
    }

    for module, keywords in name_modules.items():
        for keyword in keywords:
            if keyword.lower() in name.lower():
                return module

    return '其他'


def classify_priority(name, module):
    """优先级分类"""

    # P0: 核心流程
    p0_keywords = [
        '登录', '登出', 'Token 刷新',
        '创建展览', '发布展览', '关闭展览',
        '创建订单', '支付', '退款',
        '核销', '生成 QR',
        '会员信息', '积分赚取'
    ]

    # P2: 边界/异常/安全
    p2_keywords = [
        '超量', '负数', '重复', '不存在', '无效', '异常',
        '并发', '压力', 'SQL 注入', 'XSS', '越权',
        '0 张', '已关闭', '已使用', '已过期',
        '权限', '越权', '隔离'
    ]

    # 检查 P0
    for keyword in p0_keywords:
        if keyword in name:
            return 'P0'

    # 检查 P2
    for keyword in p2_keywords:
        if keyword in name:
            return 'P2'

    # 特殊模块处理
    p0_modules = ['认证授权', '票务管理']
    if module in p0_modules and '查询' not in name and '列表' not in name:
        return 'P0'

    # 默认 P1
    return 'P1'


def generate_categorized_apifox(test_cases, output_file):
    """生成分类清晰的 Apifox 文件"""

    # 按模块分组
    module_groups = defaultdict(list)
    for case in test_cases:
        module_groups[case['module']].append(case)

    # 生成 paths
    paths = {}
    for case in test_cases:
        url = case["request"]["url"].replace('"', '').replace("'", '')

        # 提取路径
        if '://' in url:
            parts = url.split('/')
            path = '/' + '/'.join(parts[3:])
        else:
            path = url

        if not path:
            continue

        path = path.strip('"').strip("'")

        if path not in paths:
            paths[path] = {}

        method = case["request"]["method"].lower()

        operation = {
            "summary": f"[{case['module']}] {case['name']}",
            "description": f"**优先级：{case['priority']}**\n\n**预期结果：**\n{case['expected']}",
            "operationId": f"{case['module']}_{case['id'].replace('.', '_')}",
            "tags": [case['module'], case['priority']],
            "responses": {}
        }

        # 安全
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

        # Body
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

        paths[path][method] = operation

    # 生成 tags
    tags = []
    module_stats = {}
    for module in sorted(module_groups.keys()):
        cases = module_groups[module]
        p0 = sum(1 for c in cases if c['priority'] == 'P0')
        p1 = sum(1 for c in cases if c['priority'] == 'P1')
        p2 = sum(1 for c in cases if c['priority'] == 'P2')
        module_stats[module] = {'total': len(cases), 'p0': p0, 'p1': p1, 'p2': p2}

        tags.append({
            "name": module,
            "description": f"{len(cases)} 个用例 (P0:{p0}, P1:{p1}, P2:{p2})"
        })

    # 生成 OpenAPI
    apifox_data = {
        "openapi": "3.0.0",
        "info": {
            "title": "观澜博物馆 API 测试集合（分类清晰版）",
            "description": f"共 {len(test_cases)} 个测试用例，{len(paths)} 个接口\n\n**12 个业务模块 + 3 级优先级分类**\n\n- 🔴 P0：核心流程（必须通过）\n- 🟡 P1：重要功能（应该通过）\n- 🟢 P2：边界/异常（优化项）",
            "version": "3.0.0"
        },
        "servers": [
            {
                "url": "{{BASE_URL}}",
                "description": "本地开发环境"
            }
        ],
        "paths": paths,
        "tags": tags,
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

    # 保存
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(apifox_data, f, ensure_ascii=False, indent=2)

    print(f"\n[+] 生成完成：{output_file}")
    print(f"   - 测试用例：{len(test_cases)}")
    print(f"   - API 路径：{len(paths)}")
    print(f"   - 业务模块：{len(module_groups)}")

    print(f"\n[+] 模块分布：")
    for module in sorted(module_groups.keys()):
        stats = module_stats[module]
        print(f"   {module:12s}: {stats['total']:3d} 个 (P0:{stats['p0']} P1:{stats['p1']} P2:{stats['p2']})")


if __name__ == "__main__":
    md_file = Path(__file__).parent.parent / "docs" / "Testing_Complete.md"
    output_file = Path(__file__).parent.parent / "docs" / "apifox_import_final.json"

    print(f"[*] 读取：{md_file}")
    test_cases = extract_test_cases(md_file)

    print(f"[*] 提取：{len(test_cases)} 个测试用例")

    generate_categorized_apifox(test_cases, output_file)

    print("\n[+] 完成！")
