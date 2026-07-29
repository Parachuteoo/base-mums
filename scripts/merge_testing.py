#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
合并 Testing.md 和补充测试用例
"""

from pathlib import Path

def merge_testing_files():
    """合并 Testing.md 和 TESTING_SUPPLEMENT.md"""

    base_file = Path(__file__).parent.parent / "docs" / "Testing.md"
    supplement_file = Path(__file__).parent.parent / "docs" / "TESTING_SUPPLEMENT.md"
    output_file = Path(__file__).parent.parent / "docs" / "Testing_Complete.md"

    print(f"[*] 读取基础测试文件: {base_file}")
    with open(base_file, 'r', encoding='utf-8') as f:
        base_content = f.read()

    print(f"[*] 读取补充测试文件: {supplement_file}")
    with open(supplement_file, 'r', encoding='utf-8') as f:
        supplement_content = f.read()

    # 在文件末尾添加补充内容
    merged_content = base_content + "\n\n---\n\n" + supplement_content

    print(f"[*] 写入合并文件: {output_file}")
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write(merged_content)

    print(f"[+] 合并完成！")
    print(f"    - 基础测试: {base_file}")
    print(f"    - 补充测试: {supplement_file}")
    print(f"    - 输出文件: {output_file}")

    # 统计信息
    base_lines = len(base_content.split('\n'))
    supplement_lines = len(supplement_content.split('\n'))
    print(f"\n[+] 统计:")
    print(f"    - 基础测试: {base_lines} 行")
    print(f"    - 补充测试: {supplement_lines} 行")
    print(f"    - 总计: {base_lines + supplement_lines} 行")

if __name__ == "__main__":
    merge_testing_files()
