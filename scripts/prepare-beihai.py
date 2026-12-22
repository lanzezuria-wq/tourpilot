"""只读取已核对的 B-BH-01 附件，生成本机 Vue 演示数据。"""

import argparse
import datetime
import hashlib
import json
import zipfile
from decimal import Decimal
from pathlib import Path
from xml.etree import ElementTree


SOURCE_HASH = "3efdd22b9bbbb73d07b3674dd21edbc9f32b742d20db3b4d3db7f445bf858966"
OUTPUT = Path(__file__).resolve().parents[1] / "frontend/src/data/beihai.local.json"


def read_months(source):
    # 只接受这一版已核对的工作簿。换版本时先复核列顺序、单位和日期规则。
    if hashlib.sha256(source.read_bytes()).hexdigest() != SOURCE_HASH:
        raise ValueError("附件版本不匹配，请复核表头、单位和月份后再处理。")
    with zipfile.ZipFile(source) as book:
        strings = ElementTree.fromstring(book.read("xl/sharedStrings.xml"))
        labels = ["".join(item.itertext()) for item in strings]
        sheet = ElementTree.fromstring(book.read("xl/worksheets/sheet1.xml"))

    months = {}
    for row in sheet.findall(".//{*}row")[2:]:
        values = []
        for cell in row.findall("{*}c"):
            value = cell.findtext("{*}v", "")
            values.append(labels[int(value)] if cell.get("t") == "s" else value)
        if not any(values):
            continue
        rank, amount, origin, city, serial = values
        date = datetime.date(1899, 12, 30) + datetime.timedelta(days=int(serial))
        month = date.strftime("%Y-%m")
        group = months.setdefault(month, {})
        if city != "北海市" or origin in group or int(rank) != len(group) + 1:
            raise ValueError(f"{month} 客源地或序号异常")
        # 保留百分之一万人天的整数，分组求和时不丢失小数精度。
        group[origin] = int(Decimal(amount) * 100)
    if len(months) != 12 or any(len(group) != 10 for group in months.values()):
        raise ValueError("月份或地区数量与登记表不符")
    return dict(sorted(months.items()))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("workbook", type=Path, help="B-BH-01 原始 xlsx 文件")
    args = parser.parse_args()
    try:
        months = read_months(args.workbook)
        payload = json.dumps(months, ensure_ascii=False, indent=2)
        OUTPUT.write_text(payload + "\n", encoding="utf-8")
    except (OSError, ValueError) as error:
        parser.error(str(error))
    print(f"已读取 12 个月、120 条记录，写入 {OUTPUT.name}")


if __name__ == "__main__":
    main()
