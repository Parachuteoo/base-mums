#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""分析测试用例覆盖率"""

import re
from pathlib import Path

md_file = Path('C:/Users/Sadsobig/Desktop/1/base-mums/docs/Testing_Complete.md')
content = md_file.read_text(encoding='utf-8')

# 找到所有 #### 标题
all_cases = re.findall(r'\n####\s*(\d+(?:\.\d+)?)\.?\s+([^\n]+)', content)
print(f'Total cases found: {len(all_cases)}')

# 检查哪些有 curl 命令
with_curl = []
without_curl = []

for case_num, case_name in all_cases:
    # 找到这个用例的内容
    pattern = rf'\n####\s*{re.escape(case_num)}\.?\s+{re.escape(case_name)}\n([\s\S]*?)(?=\n####\s*\d+|\Z)'
    match = re.search(pattern, content)
    if match:
        case_content = match.group(1)
        if '```bash' in case_content or 'curl' in case_content:
            with_curl.append(f'{case_num}. {case_name}')
        else:
            without_curl.append(f'{case_num}. {case_name}')

print(f'\nWith curl: {len(with_curl)}')
print(f'Without curl: {len(without_curl)}')

print('\nCases WITHOUT curl:')
for case in without_curl:
    print(f'  {case}')
