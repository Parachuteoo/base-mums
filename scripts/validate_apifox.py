#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
验证 Apifox 导入文件
"""

import json
from pathlib import Path

def validate_apifox_json(json_file):
    """验证 Apifox 导入文件的完整性"""

    with open(json_file, 'r', encoding='utf-8') as f:
        data = json.load(f)

    print("=" * 60)
    print("Apifox 导入文件验证报告")
    print("=" * 60)

    # 1. OpenAPI 版本
    print(f"\n[1] OpenAPI 版本: {data.get('openapi', '❌ 缺失')}")

    # 2. 基本信息
    info = data.get('info', {})
    print(f"\n[2] 项目信息:")
    print(f"    - 标题: {info.get('title', '❌ 缺失')}")
    print(f"    - 描述: {info.get('description', '❌ 缺失')}")
    print(f"    - 版本: {info.get('version', '❌ 缺失')}")

    # 3. Servers
    servers = data.get('servers', [])
    print(f"\n[3] 服务器配置: {len(servers)} 个")
    for server in servers:
        print(f"    - {server.get('url')} ({server.get('description')})")

    # 4. Paths
    paths = data.get('paths', {})
    print(f"\n[4] API 路径: {len(paths)} 个")

    # 统计 HTTP 方法
    method_stats = {}
    for path, methods in paths.items():
        for method in methods.keys():
            method_stats[method] = method_stats.get(method, 0) + 1

    print(f"    - GET: {method_stats.get('get', 0)}")
    print(f"    - POST: {method_stats.get('post', 0)}")
    print(f"    - PUT: {method_stats.get('put', 0)}")
    print(f"    - DELETE: {method_stats.get('delete', 0)}")
    print(f"    - PATCH: {method_stats.get('patch', 0)}")

    # 5. 按模块分类统计
    modules = {
        'auth': [],
        'exhibition': [],
        'timeslot': [],
        'reservation': [],
        'payment': [],
        'ticket': [],
        'verify': [],
        'member': [],
        'guide': [],
        'report': [],
        'dashboard': [],
        'other': []
    }

    for path in paths.keys():
        if '/auth' in path:
            modules['auth'].append(path)
        elif '/exhibition' in path:
            modules['exhibition'].append(path)
        elif '/timeslot' in path:
            modules['timeslot'].append(path)
        elif '/reservation' in path:
            modules['reservation'].append(path)
        elif '/payment' in path:
            modules['payment'].append(path)
        elif '/ticket' in path:
            modules['ticket'].append(path)
        elif '/verify' in path:
            modules['verify'].append(path)
        elif '/member' in path:
            modules['member'].append(path)
        elif '/guide' in path:
            modules['guide'].append(path)
        elif '/report' in path:
            modules['report'].append(path)
        elif '/dashboard' in path:
            modules['dashboard'].append(path)
        else:
            modules['other'].append(path)

    print(f"\n[5] 模块分布:")
    for module, paths_list in modules.items():
        if paths_list:
            print(f"    - {module}: {len(paths_list)} 个接口")

    # 6. Security Schemes
    security = data.get('components', {}).get('securitySchemes', {})
    print(f"\n[6] 安全方案: {len(security)} 个")
    for name, scheme in security.items():
        print(f"    - {name}: {scheme.get('type')} ({scheme.get('scheme')})")

    # 7. 检查是否有请求体示例
    print(f"\n[7] 请求体示例检查:")
    paths_with_body = 0
    for path, methods in paths.items():
        for method, details in methods.items():
            if 'requestBody' in details:
                paths_with_body += 1
    print(f"    - {paths_with_body} 个接口包含请求体")

    # 8. 检查是否有响应示例
    print(f"\n[8] 响应示例检查:")
    paths_with_response = 0
    for path, methods in paths.items():
        for method, details in methods.items():
            if 'responses' in details:
                for status, response in details['responses'].items():
                    if 'content' in response:
                        paths_with_response += 1
                        break
    print(f"    - {paths_with_response} 个接口包含响应示例")

    # 9. 验证结果
    print("\n" + "=" * 60)
    print("验证结果:")
    print("=" * 60)

    errors = []

    if not data.get('openapi'):
        errors.append("❌ 缺少 openapi 版本")

    if not paths:
        errors.append("❌ 没有 API 路径")

    if not servers:
        errors.append("⚠️  没有配置服务器")

    if errors:
        for error in errors:
            print(error)
    else:
        print("[+] 文件结构完整，可以导入 Apifox！")

    print("\n" + "=" * 60)
    print("导入建议:")
    print("=" * 60)
    print("""
1. 打开 Apifox → 进入项目 → 点击「导入」
2. 选择「从文件导入」→ 上传 apifox_import.json
3. 导入后建议：
   - 添加环境变量 BASE_URL
   - 添加环境变量 ACCESS_TOKEN（用于认证接口）
   - 创建测试集（如"Phase 2 测试"）
   - 运行自动化测试
""")


if __name__ == "__main__":
    json_file = Path(__file__).parent.parent / "docs" / "apifox_import.json"

    if not json_file.exists():
        print(f"❌ 文件不存在: {json_file}")
        print("请先运行: python3 scripts/generate_apifox.py")
        exit(1)

    validate_apifox_json(json_file)
